import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { catchError, firstValueFrom, of, throwError } from 'rxjs';
import { TranslatePipe } from '../i18n/translate.pipe';
import { TranslationService } from '../i18n/translation.service';
import { TranslationKey } from '../i18n/translations';
import { CardList } from './card-list';
import { Game, GameApi, LeaderboardEntry } from './game-api';
import { Leaderboard } from './leaderboard';
import { Reveal } from './reveal';
import { findSavedGameId, saveGame } from './saved-game';
import { shareText } from './share-text';

@Component({
  selector: 'app-game-page',
  imports: [CardList, Reveal, Leaderboard, TranslatePipe],
  templateUrl: './game-page.html',
  styleUrl: './game-page.scss',
})
export class GamePage implements OnInit {
  private readonly api = inject(GameApi);
  private readonly translation = inject(TranslationService);

  protected readonly loading = signal(true);
  protected readonly busy = signal(false);
  protected readonly errorKey = signal<TranslationKey | null>(null);
  protected readonly copied = signal(false);
  protected readonly game = signal<Game | null>(null);
  protected readonly leaderboard = signal<LeaderboardEntry[]>([]);

  async ngOnInit(): Promise<void> {
    await this.run(async () => {
      const { date } = await firstValueFrom(this.api.today());
      const savedGameId = findSavedGameId(date);
      if (savedGameId) {
        await this.showGame(await this.findGame(savedGameId));
      }
      if (!this.game()) {
        this.leaderboard.set(await firstValueFrom(this.api.leaderboard(date)));
      }
    });
    this.loading.set(false);
  }

  protected async start(): Promise<void> {
    await this.run(async () => {
      const game = await firstValueFrom(this.api.start());
      saveGame({ gameId: game.id, roundDate: game.roundDate });
      await this.showGame(game);
    });
  }

  protected async submitTry(game: Game, order: number[]): Promise<void> {
    await this.run(async () =>
      this.showGame(await firstValueFrom(this.api.submitTry(game.id, order))),
    );
  }

  protected async publishScore(event: Event, game: Game, nickname: string): Promise<void> {
    event.preventDefault();
    await this.run(async () =>
      this.showGame(
        await firstValueFrom(
          this.api
            .publishScore(game.id, nickname)
            .pipe(
              catchError((error: HttpErrorResponse) =>
                throwError(() => (error.status === 409 ? new NicknameTakenError() : error)),
              ),
            ),
        ),
      ),
    );
  }

  protected async share(game: Game): Promise<void> {
    const headingKey = game.tries.length === 1 ? 'share.headingOne' : 'share.heading';
    const heading = this.translation.translate(headingKey, {
      date: game.roundDate,
      count: game.tries.length,
    });
    await navigator.clipboard.writeText(shareText(heading, game.tries, document.baseURI));
    this.copied.set(true);
  }

  private async showGame(game: Game | null): Promise<void> {
    this.game.set(game);
    if (game) {
      this.leaderboard.set(await firstValueFrom(this.api.leaderboard(game.roundDate)));
    }
  }

  private findGame(gameId: string): Promise<Game | null> {
    return firstValueFrom(
      this.api
        .find(gameId)
        .pipe(
          catchError((error: HttpErrorResponse) =>
            error.status === 404 ? of(null) : throwError(() => error),
          ),
        ),
    );
  }

  private async run(action: () => Promise<void>): Promise<void> {
    this.busy.set(true);
    this.errorKey.set(null);
    try {
      await action();
    } catch (error) {
      this.errorKey.set(describeError(error));
    } finally {
      this.busy.set(false);
    }
  }
}

class NicknameTakenError extends Error {}

function describeError(error: unknown): TranslationKey {
  if (error instanceof NicknameTakenError) {
    return 'errors.nicknameTaken';
  }
  if (error instanceof HttpErrorResponse && error.status === 503) {
    return 'errors.notReady';
  }
  return 'errors.generic';
}

import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Language } from '../i18n/translation.service';

export type Texts = Record<Language, string>;

export interface Card {
  card: number;
  title: Texts;
  locked: boolean;
}

export interface RevealedCard {
  card: number;
  year: number;
  month: number | null;
  day: number | null;
  title: Texts;
  explanation: Texts;
  source: string;
}

export interface Game {
  id: string;
  roundDate: string;
  status: 'IN_PROGRESS' | 'SOLVED';
  cards: Card[];
  tries: boolean[][];
  reveal: RevealedCard[] | null;
  nickname: string | null;
}

export interface LeaderboardEntry {
  nickname: string;
  tries: number;
  durationSeconds: number;
  lutteSuisseChampion: boolean;
}

@Injectable({ providedIn: 'root' })
export class GameApi {
  private readonly http = inject(HttpClient);

  today(): Observable<{ date: string }> {
    return this.http.get<{ date: string }>('api/challenges/today');
  }

  start(): Observable<Game> {
    return this.http.post<Game>('api/games', null);
  }

  find(gameId: string): Observable<Game> {
    return this.http.get<Game>(`api/games/${gameId}`);
  }

  submitTry(gameId: string, order: number[]): Observable<Game> {
    return this.http.post<Game>(`api/games/${gameId}/tries`, { order });
  }

  publishScore(gameId: string, nickname: string): Observable<Game> {
    return this.http.put<Game>(`api/games/${gameId}/score`, {
      nickname,
      lutteSuisseChampion: isLutteSuisseChampion(),
    });
  }

  leaderboard(roundDate: string): Observable<LeaderboardEntry[]> {
    return this.http.get<LeaderboardEntry[]>(`api/challenges/${roundDate}/leaderboard`);
  }
}

// Lutte suisse runs on the same domain and stores this key when the player wins the final bout.
function isLutteSuisseChampion(): boolean {
  try {
    return localStorage.getItem('lutte-suisse-crowned') === 'yes';
  } catch {
    return false;
  }
}

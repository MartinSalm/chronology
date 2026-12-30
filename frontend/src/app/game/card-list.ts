import { CdkDrag, CdkDragDrop, CdkDropList, moveItemInArray } from '@angular/cdk/drag-drop';
import { ChangeDetectorRef, Component, inject, input, linkedSignal, output } from '@angular/core';
import { TranslatePipe } from '../i18n/translate.pipe';
import { TranslationService } from '../i18n/translation.service';
import { Card } from './game-api';

@Component({
  selector: 'app-card-list',
  imports: [CdkDropList, CdkDrag, TranslatePipe],
  template: `
    <p class="end">{{ 'game.oldest' | translate }}</p>
    <ol
      cdkDropList
      cdkDropListLockAxis="y"
      [cdkDropListSortPredicate]="canDropAt"
      (cdkDropListDropped)="drop($event)"
    >
      @for (card of arrangement(); track card.card; let position = $index) {
        <li
          cdkDrag
          [cdkDragDisabled]="card.locked || disabled()"
          [class.locked]="card.locked"
          [style.--card-color]="cardColors[card.card]"
        >
          <span class="title">{{ card.title[translation.language()] }}</span>
          @if (card.locked) {
            <span class="mark" [attr.aria-label]="'game.locked' | translate">✓</span>
          } @else {
            <span class="moves">
              <button
                type="button"
                [attr.aria-label]="'game.moveUp' | translate"
                [disabled]="disabled() || !canMove(position, -1)"
                (click)="move(position, -1)"
              >
                ↑
              </button>
              <button
                type="button"
                [attr.aria-label]="'game.moveDown' | translate"
                [disabled]="disabled() || !canMove(position, 1)"
                (click)="move(position, 1)"
              >
                ↓
              </button>
            </span>
          }
        </li>
      }
    </ol>
    <p class="end">{{ 'game.newest' | translate }}</p>
    <button class="primary" type="button" [disabled]="disabled()" (click)="submit()">
      {{ 'game.check' | translate }}
    </button>
  `,
  styles: `
    :host {
      display: grid;
      gap: 8px;
    }

    .end {
      margin: 0;
      color: var(--muted);
      font-size: 0.85rem;
    }

    ol {
      display: grid;
      gap: 8px;
      margin: 0;
      padding: 0;
      list-style: none;
    }

    li {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      min-height: 60px;
      padding: 8px 8px 8px 16px;
      border: 1px solid var(--border);
      border-left: 6px solid var(--card-color);
      border-radius: 8px;
      background: var(--surface);
      cursor: grab;
      touch-action: none;
    }

    li.locked {
      border-color: var(--accent);
      background: color-mix(in srgb, var(--accent) 16%, var(--surface));
      cursor: default;
    }

    .title {
      font-weight: 600;
    }

    .mark {
      padding: 0 14px;
      color: var(--accent);
      font-weight: 700;
    }

    .moves {
      display: flex;
      gap: 4px;
    }

    .moves button {
      padding: 0 14px;
    }

    .cdk-drag-preview {
      box-shadow: 0 6px 20px rgb(0 0 0 / 20%);
    }

    .cdk-drag-placeholder {
      opacity: 0.4;
    }

    .cdk-drop-list-dragging li:not(.cdk-drag-placeholder) {
      transition: transform 200ms ease;
    }
  `,
})
export class CardList {
  readonly cards = input.required<Card[]>();
  readonly disabled = input(false);
  readonly tried = output<number[]>();

  protected readonly translation = inject(TranslationService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  // One colour per card, kept wherever it moves; green is left for the locked ones.
  protected readonly cardColors = ['#3b6fd8', '#e07b39', '#8e55c9', '#d6457a', '#c9a227'];
  protected readonly arrangement = linkedSignal(() => [...this.cards()]);

  protected readonly canDropAt = (index: number): boolean => !this.arrangement()[index].locked;

  protected drop(event: CdkDragDrop<Card[]>): void {
    const moved = this.arrangement().filter((card) => !card.locked);
    const from = moved.indexOf(this.arrangement()[event.previousIndex]);
    const to = this.unlockedIndexAt(event.currentIndex);
    moveItemInArray(moved, from, to);
    this.arrangement.set(this.arrangement().map((card) => (card.locked ? card : moved.shift()!)));
    // The drag library has just removed its offsets: redraw now, or the old order shows for a frame.
    this.changeDetector.detectChanges();
  }

  protected canMove(position: number, direction: -1 | 1): boolean {
    return this.nextUnlocked(position, direction) !== null;
  }

  protected move(position: number, direction: -1 | 1): void {
    const target = this.nextUnlocked(position, direction);
    if (target === null) {
      return;
    }
    const arrangement = [...this.arrangement()];
    [arrangement[position], arrangement[target]] = [arrangement[target], arrangement[position]];
    this.arrangement.set(arrangement);
  }

  protected submit(): void {
    this.tried.emit(this.arrangement().map((card) => card.card));
  }

  private nextUnlocked(position: number, direction: -1 | 1): number | null {
    for (
      let index = position + direction;
      index >= 0 && index < this.arrangement().length;
      index += direction
    ) {
      if (!this.arrangement()[index].locked) {
        return index;
      }
    }
    return null;
  }

  private unlockedIndexAt(position: number): number {
    return this.arrangement()
      .slice(0, position)
      .filter((card) => !card.locked).length;
  }
}

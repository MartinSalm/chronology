import { Component, inject, input } from '@angular/core';
import { TranslatePipe } from '../i18n/translate.pipe';
import { TranslationService } from '../i18n/translation.service';
import { RevealedCard } from './game-api';

@Component({
  selector: 'app-reveal',
  imports: [TranslatePipe],
  template: `
    <ol>
      @for (card of cards(); track card.card) {
        <li>
          <p class="date">{{ formatDate(card) }}</p>
          <h3>{{ card.title[translation.language()] }}</h3>
          <p>{{ card.explanation[translation.language()] }}</p>
          <a [href]="card.source" target="_blank" rel="noopener">{{
            'reveal.source' | translate
          }}</a>
        </li>
      }
    </ol>
  `,
  styles: `
    ol {
      display: grid;
      gap: 12px;
      margin: 0;
      padding: 0;
      list-style: none;
    }

    li {
      padding: 12px 16px;
      border: 1px solid var(--border);
      border-radius: 8px;
      background: var(--surface);
    }

    .date {
      margin: 0;
      color: var(--accent);
      font-weight: 700;
    }

    h3 {
      margin: 2px 0 6px;
      font-size: 1rem;
    }

    p {
      margin: 0 0 6px;
    }

    a {
      color: var(--muted);
      font-size: 0.85rem;
    }
  `,
})
export class Reveal {
  readonly cards = input.required<RevealedCard[]>();

  protected readonly translation = inject(TranslationService);

  protected formatDate(card: RevealedCard): string {
    if (card.month === null) {
      return String(card.year);
    }
    const date = new Date(0);
    date.setUTCFullYear(card.year, card.month - 1, card.day ?? 1);
    const options: Intl.DateTimeFormatOptions =
      card.day === null
        ? { month: 'long', year: 'numeric', timeZone: 'UTC' }
        : { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC' };
    return new Intl.DateTimeFormat(this.translation.language(), options).format(date);
  }
}

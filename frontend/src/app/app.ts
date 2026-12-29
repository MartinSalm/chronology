import { Component } from '@angular/core';
import { LanguageSelect } from './i18n/language-select';
import { TranslatePipe } from './i18n/translate.pipe';

@Component({
  selector: 'app-root',
  imports: [LanguageSelect, TranslatePipe],
  template: `
    <header>
      <h1>{{ 'app.title' | translate }}</h1>
      <app-language-select />
    </header>
    <main></main>
  `,
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      min-height: 100dvh;
      max-width: 720px;
      margin: 0 auto;
      padding: 0 16px;
    }

    header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      padding: 16px 0 12px;
    }

    h1 {
      margin: 0;
      font-size: 1.25rem;
      letter-spacing: -0.01em;
    }

    main {
      flex: 1;
    }
  `,
})
export class App {}

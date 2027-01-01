import { Translations } from './translations';

export const de: Translations = {
  app: {
    title: 'Chronologie',
  },
  language: {
    label: 'Sprache',
  },
  intro: {
    title: 'Bringe fünf Momente der Schweizer Geschichte in die richtige Reihenfolge',
    text: 'Jeden Tag dieselben fünf Ereignisse für alle. Ordne sie vom ältesten zum jüngsten und prüfe: Karten am richtigen Platz werden festgehalten. Versuche es so oft wie nötig; weniger Versuche, besserer Rang.',
    start: 'Karten des Tages zeigen',
  },
  game: {
    tryNumber: 'Versuch {current}',
    oldest: 'Am ältesten',
    newest: 'Am jüngsten',
    check: 'Reihenfolge prüfen',
    moveUp: 'Nach oben',
    moveDown: 'Nach unten',
    locked: 'Am richtigen Platz',
    solvedTitle: 'Alles in der richtigen Reihenfolge!',
    solved: 'Gelöst in {count} Versuchen. Morgen gibt es eine neue Runde.',
    solvedOne: 'Im ersten Versuch gelöst. Morgen gibt es eine neue Runde.',
    copy: 'Ergebnis kopieren',
    copied: 'Kopiert',
    nickname: 'Name in der Rangliste',
    add: 'Eintragen',
  },
  share: {
    heading: 'Chronologie {date} — {count} Versuche',
    headingOne: 'Chronologie {date} — 1 Versuch',
  },
  reveal: {
    source: 'Quelle',
  },
  errors: {
    nicknameTaken: 'Dieser Name steht schon in der heutigen Rangliste. Wähle einen anderen.',
    notReady: 'Die Karten des Tages sind noch nicht bereit. Versuche es später noch einmal.',
    generic: 'Etwas ist schiefgelaufen. Lade die Seite neu, um weiterzuspielen.',
  },
  leaderboard: {
    title: 'Rangliste des Tages',
    empty: 'Noch keine Ergebnisse.',
    player: 'Spieler',
    tries: 'Versuche',
    time: 'Zeit',
    champion: 'Schwingerkönig oder Schwingerkönigin',
  },
};

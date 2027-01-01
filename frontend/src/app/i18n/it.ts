import { Translations } from './translations';

export const it: Translations = {
  app: {
    title: 'Cronologia',
  },
  language: {
    label: 'Lingua',
  },
  intro: {
    title: 'Metti in ordine cinque momenti della storia svizzera',
    text: 'Ogni giorno, gli stessi cinque eventi per tutti. Ordinali dal più antico al più recente, poi verifica: le carte al posto giusto si bloccano. Prova tutte le volte che serve; meno tentativi, migliore classifica.',
    start: 'Mostra le carte del giorno',
  },
  game: {
    tryNumber: 'Tentativo {current}',
    oldest: 'Il più antico',
    newest: 'Il più recente',
    check: "Verifica l'ordine",
    moveUp: 'Sposta su',
    moveDown: 'Sposta giù',
    locked: 'Al posto giusto',
    solvedTitle: 'Tutto in ordine!',
    solved: 'Risolto in {count} tentativi. Una nuova partita domani.',
    solvedOne: 'Risolto al primo tentativo. Una nuova partita domani.',
    copy: 'Copia il risultato',
    copied: 'Copiato',
    nickname: 'Nome in classifica',
    add: 'Aggiungi',
  },
  share: {
    heading: 'Cronologia {date} — {count} tentativi',
    headingOne: 'Cronologia {date} — 1 tentativo',
  },
  reveal: {
    source: 'Fonte',
  },
  errors: {
    nicknameTaken: 'Questo nome è già nella classifica di oggi. Scegline un altro.',
    notReady: 'Le carte del giorno non sono ancora pronte. Riprova più tardi.',
    generic: 'Qualcosa è andato storto. Ricarica la pagina per continuare.',
  },
  leaderboard: {
    title: 'Classifica del giorno',
    empty: 'Ancora nessun punteggio.',
    player: 'Giocatore',
    tries: 'Tentativi',
    time: 'Tempo',
    champion: 'Re o regina della lotta svizzera',
  },
};

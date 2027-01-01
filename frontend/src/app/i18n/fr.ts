import { Translations } from './translations';

export const fr: Translations = {
  app: {
    title: 'Chronologie',
  },
  language: {
    label: 'Langue',
  },
  intro: {
    title: "Remettez dans l'ordre cinq moments de l'histoire suisse",
    text: "Chaque jour, les cinq mêmes événements pour tout le monde. Classez-les du plus ancien au plus récent, puis vérifiez : les cartes bien placées se bloquent. Essayez autant de fois que nécessaire ; moins d'essais, meilleur classement.",
    start: 'Voir les cartes du jour',
  },
  game: {
    tryNumber: 'Essai {current}',
    oldest: 'Le plus ancien',
    newest: 'Le plus récent',
    check: "Vérifier l'ordre",
    moveUp: 'Monter',
    moveDown: 'Descendre',
    locked: 'Bien placée',
    solvedTitle: "Tout est dans l'ordre !",
    solved: 'Réussi en {count} essais. Une nouvelle manche demain.',
    solvedOne: 'Réussi du premier coup. Une nouvelle manche demain.',
    copy: 'Copier le résultat',
    copied: 'Copié',
    nickname: 'Nom dans le classement',
    add: 'Ajouter',
  },
  share: {
    heading: 'Chronologie {date} — {count} essais',
    headingOne: 'Chronologie {date} — 1 essai',
  },
  reveal: {
    source: 'Source',
  },
  errors: {
    nicknameTaken: 'Ce nom est déjà dans le classement du jour. Choisissez-en un autre.',
    notReady: 'Les cartes du jour ne sont pas encore prêtes. Réessayez plus tard.',
    generic: 'Une erreur est survenue. Rechargez la page pour continuer.',
  },
  leaderboard: {
    title: 'Classement du jour',
    empty: 'Aucun score pour le moment.',
    player: 'Joueur',
    tries: 'Essais',
    time: 'Temps',
    champion: 'Roi ou reine de la lutte suisse',
  },
};

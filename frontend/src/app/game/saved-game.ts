const STORAGE_KEY = 'chronology.game';

interface SavedGame {
  gameId: string;
  roundDate: string;
}

export function saveGame(savedGame: SavedGame): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(savedGame));
}

export function findSavedGameId(roundDate: string): string | null {
  const storedValue = localStorage.getItem(STORAGE_KEY);
  if (!storedValue) {
    return null;
  }
  const savedGame = JSON.parse(storedValue) as SavedGame;
  return savedGame.roundDate === roundDate ? savedGame.gameId : null;
}

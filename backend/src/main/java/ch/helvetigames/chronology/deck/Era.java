package ch.helvetigames.chronology.deck;

public enum Era {
	BEFORE_1800,
	FROM_1800_TO_1944,
	FROM_1945_TO_1989,
	FROM_1990;

	public static Era of(int year) {
		if (year < 1800) {
			return BEFORE_1800;
		}
		if (year < 1945) {
			return FROM_1800_TO_1944;
		}
		if (year < 1990) {
			return FROM_1945_TO_1989;
		}
		return FROM_1990;
	}
}

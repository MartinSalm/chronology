package ch.helvetigames.chronology.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDate;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class RoundNotFoundException extends RuntimeException {

	public RoundNotFoundException(LocalDate date) {
		super("No round scheduled for " + date);
	}

}

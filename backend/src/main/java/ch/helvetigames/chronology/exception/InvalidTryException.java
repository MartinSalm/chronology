package ch.helvetigames.chronology.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidTryException extends RuntimeException {

	public InvalidTryException(String message) {
		super(message);
	}

}

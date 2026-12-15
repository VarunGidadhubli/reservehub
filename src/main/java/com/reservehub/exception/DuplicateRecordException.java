package com.reservehub.exception;

public class DuplicateRecordException extends RuntimeException {

	public DuplicateRecordException(String message) {
		super(message);
	}
}
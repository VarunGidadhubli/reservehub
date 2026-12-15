package com.reservehub.exception;

public class MandatoryFieldMissingException extends RuntimeException{

	public MandatoryFieldMissingException(String message) {
		super(message);
	}
}

package com.lh.student.exception;

public class EmailTakenException extends RuntimeException {

	public EmailTakenException(String email) {
		super("E-mail " + email + " is already taken");
	}
}

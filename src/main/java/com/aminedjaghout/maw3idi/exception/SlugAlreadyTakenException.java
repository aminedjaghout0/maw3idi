package com.aminedjaghout.maw3idi.exception;

/** 409 — another business already uses this URL slug. */
public class SlugAlreadyTakenException extends RuntimeException {
    public SlugAlreadyTakenException(String message) {
        super(message);
    }
}

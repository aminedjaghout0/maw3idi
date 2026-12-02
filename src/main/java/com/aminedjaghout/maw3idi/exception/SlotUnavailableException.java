package com.aminedjaghout.maw3idi.exception;

/** 409 — the requested slot conflicts with an existing appointment. */
public class SlotUnavailableException extends RuntimeException {
    public SlotUnavailableException(String message) {
        super(message);
    }
}

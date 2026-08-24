package com.smartlab.api.api.concurrent;

public class BookingConflictException extends RuntimeException {
    public BookingConflictException(String message) { super(message); }
}

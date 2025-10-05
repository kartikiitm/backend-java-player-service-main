package com.app.playerservicejava.exception;

public class DuplicatePlayerException extends RuntimeException {
    public DuplicatePlayerException(String playerId) {
        super("Player already exists with id: " + playerId);
    }
}


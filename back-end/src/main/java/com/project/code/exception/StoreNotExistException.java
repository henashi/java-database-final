package com.project.code.exception;

public class StoreNotExistException extends RuntimeException{
    public StoreNotExistException(String message) {
        super(message);
    }
}

package com.example.blog.exception;

public class UnauthorizedException extends BlogException {

    public UnauthorizedException(String message) {
        super(401, message);
    }
}

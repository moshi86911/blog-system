package com.example.blog.exception;

import lombok.Getter;

@Getter
public class BlogException extends RuntimeException {

    private final int code;

    public BlogException(String message) {
        super(message);
        this.code = 500;
    }

    public BlogException(int code, String message) {
        super(message);
        this.code = code;
    }
}

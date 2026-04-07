package com.example.blog.exception;

public class ResourceNotFoundException extends BlogException {

    public ResourceNotFoundException(String message) {
        super(404, message);
    }

    public ResourceNotFoundException(String resource, Long id) {
        super(404, resource + " not found with id: " + id);
    }
}

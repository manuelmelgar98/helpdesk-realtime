package io.github.manuelmelgar98.helpdesk.shared;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Object id) {
        super("No se encontró " + resourceName + " con id: " + id);
    }
}

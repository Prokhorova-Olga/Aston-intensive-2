package aston_intensiv.notification_service.dto;

import aston_intensiv.notification_service.event.Operation;

import java.util.Objects;

public class NotificationRequest {

    private String email;
    private Operation operation;

    public NotificationRequest() {
    }

    public NotificationRequest(String email, Operation operation) {
        this.email = email;
        this.operation = operation;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Operation getOperation() {
        return operation;
    }

    public void setOperation(Operation operation) {
        this.operation = operation;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NotificationRequest that = (NotificationRequest) o;
        return Objects.equals(email, that.email) && operation == that.operation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, operation);
    }

    @Override
    public String toString() {
        return "NotificationRequest{" +
                "email='" + email + '\'' +
                ", operation=" + operation +
                '}';
    }
}

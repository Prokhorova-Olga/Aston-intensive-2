package aston_intensiv.notification_service.event;

import java.util.Objects;

public class UserEvent {
    private String email;
    private Operation operation;

    public UserEvent() {
    }

    public UserEvent(String email, Operation operation) {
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
        UserEvent userEvent = (UserEvent) o;
        return Objects.equals(email, userEvent.email) && operation == userEvent.operation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, operation);
    }

    @Override
    public String toString() {
        return "UserEvent{" +
                "email='" + email + '\'' +
                ", operation=" + operation +
                '}';
    }
}

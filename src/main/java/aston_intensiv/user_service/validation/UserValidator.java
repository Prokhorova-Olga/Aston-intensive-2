package aston_intensiv.user_service.validation;

import aston_intensiv.user_service.dto.UserCreateRequest;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {

    public void validate(UserCreateRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (request.getEmail() == null || !request.getEmail().contains("@")) {
            throw new IllegalArgumentException("Некорректный email");
        }
        if (request.getAge() == null || request.getAge() <= 0 || request.getAge() > 150) {
            throw new IllegalArgumentException("Некорректный возраст");
        }
    }
}

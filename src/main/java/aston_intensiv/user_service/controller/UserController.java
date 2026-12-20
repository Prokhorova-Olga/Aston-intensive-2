package aston_intensiv.user_service.controller;

import aston_intensiv.user_service.dto.UserCreateRequest;
import aston_intensiv.user_service.dto.UserCreateResponse;
import aston_intensiv.user_service.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserCreateResponse createUser(@RequestBody UserCreateRequest request) {
        return userService.createUser(request);
    }

    @PutMapping("/{id}")
    public UserCreateResponse updateUser(@PathVariable Long id, @RequestBody UserCreateRequest request) {
        return userService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    @GetMapping("/{id}")
    public UserCreateResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь с id " + id + " не найден"));
    }

    @GetMapping
    public List<UserCreateResponse> getAllUsers() {
        return userService.getAllUsers();
    }
}

package aston_intensiv.user_service.service;

import aston_intensiv.user_service.dto.UserCreateRequest;
import aston_intensiv.user_service.dto.UserCreateResponse;
import aston_intensiv.user_service.entity.UserEntity;
import aston_intensiv.user_service.event.Operation;
import aston_intensiv.user_service.kafka.NotificationProducer;
import aston_intensiv.user_service.mapper.UserMapper;
import aston_intensiv.user_service.repository.UserRepository;
import aston_intensiv.user_service.validation.UserValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserValidator userValidator;
    private final NotificationProducer notificationProducer;

    public UserService(UserRepository userRepository, UserMapper userMapper, UserValidator userValidator, NotificationProducer notificationProducer) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userValidator = userValidator;
        this.notificationProducer = notificationProducer;
    }

    public UserCreateResponse createUser(UserCreateRequest request) {
        userValidator.validate(request);
        UserEntity userEntity = userMapper.toEntity(request);
        UserEntity entitySaved = userRepository.save(userEntity);
        notificationProducer.send(entitySaved.getEmail(), Operation.CREATE);
        return userMapper.toResponse(entitySaved);
    }

    public UserCreateResponse updateUser(Long id, UserCreateRequest request) {
        userValidator.validate(request);
        UserEntity existing = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Пользователь с id " + id + " не найден"));
        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setAge(request.getAge());
        UserEntity entitySaved = userRepository.save(existing);
        return userMapper.toResponse(entitySaved);
    }

    public void deleteUser(Long id) {
        UserEntity existing = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Пользователь с id " + id + " не найден"));
        notificationProducer.send(existing.getEmail(), Operation.DELETE);
        userRepository.deleteById(id);
    }

    public Optional<UserCreateResponse> getUserById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse);
    }

    public List<UserCreateResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }
}

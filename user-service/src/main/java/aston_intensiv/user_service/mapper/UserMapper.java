package aston_intensiv.user_service.mapper;

import aston_intensiv.user_service.dto.UserCreateRequest;
import aston_intensiv.user_service.dto.UserCreateResponse;
import aston_intensiv.user_service.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserEntity toEntity(UserCreateRequest request) {
        return new UserEntity(
                request.getName(),
                request.getEmail(),
                request.getAge()
        );
    }

    public UserCreateResponse toResponse(UserEntity entity) {
        UserCreateResponse response = new UserCreateResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setEmail(entity.getEmail());
        response.setAge(entity.getAge());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}

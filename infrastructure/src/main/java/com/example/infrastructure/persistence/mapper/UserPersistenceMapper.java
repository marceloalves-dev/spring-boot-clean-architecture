package com.example.infrastructure.persistence.mapper;

import com.example.domain.entity.User;
import com.example.domain.valueobject.UserId;
import com.example.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    public UserJpaEntity toJpa(User user) {
        return new UserJpaEntity(
                user.getId().value(),
                user.getEmail(),
                user.getPasswordHash()
        );
    }

    public User toDomain(UserJpaEntity entity) {
        return User.reconstitute(
                new UserId(entity.getId()),
                entity.getEmail(),
                entity.getPasswordHash()
        );
    }
}

package com.guiamoney.api.user.service;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.guiamoney.api.user.domain.User;
import com.guiamoney.api.user.dto.UserMeResponse;
import com.guiamoney.api.user.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserMeResponse upsertFromJwt(Jwt jwt) {
        User savedUser = resolveOrCreateFromJwt(jwt);
        return toMeResponse(savedUser);
    }

    @Transactional
    public User resolveOrCreateFromJwt(Jwt jwt) {
        String externalAuthUserId = requiredClaim(jwt, "sub");
        requiredClaim(jwt, "role");
        String email = jwt.getClaimAsString("email");
        String fullName = jwt.getClaimAsString("name");

        User user = userRepository.findByExternalAuthUserId(externalAuthUserId)
                .orElseGet(User::new);

        user.setExternalAuthUserId(externalAuthUserId);
        user.setEmail(email);
        user.setFullName(StringUtils.hasText(fullName) ? fullName : null);

        return userRepository.save(user);
    }

    public UserMeResponse toMeResponse(User savedUser) {
        return new UserMeResponse(
                savedUser.getId(),
                savedUser.getExternalAuthUserId(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt()
        );
    }

    private String requiredClaim(Jwt jwt, String claimName) {
        String value = jwt.getClaimAsString(claimName);
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException("Missing required claim: " + claimName);
        }
        return value;
    }
}


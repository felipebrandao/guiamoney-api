package com.guiamoney.api.user.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.guiamoney.api.user.dto.UserMeResponse;
import com.guiamoney.api.user.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserMeController {

    private final UserService userService;

    public UserMeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserMeResponse getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        return userService.upsertFromJwt(jwt);
    }
}

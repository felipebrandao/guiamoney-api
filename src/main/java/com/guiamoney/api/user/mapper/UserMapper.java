package com.guiamoney.api.user.mapper;

import org.mapstruct.Mapper;

import com.guiamoney.api.user.domain.User;
import com.guiamoney.api.user.dto.UserMeResponse;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMeResponse toResponse(User user);
}


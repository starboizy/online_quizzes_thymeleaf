package dev.YB.online_quizzes.mapper;


import dev.YB.online_quizzes.dto.RegisterUserDto;
import dev.YB.online_quizzes.dto.UserDto;
import dev.YB.online_quizzes.dto.UserListingDto;
import dev.YB.online_quizzes.entities.User;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper extends BaseMapper<User, UserDto> {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    @Override
    User toEntity(UserDto userDto);

    @Override
    List<User> toEntities(List<UserDto> userDtos);

    @Override
    UserDto toDto(User user);

    @Override
    List<UserDto> toDtos(List<User> users);

    UserListingDto toUserListingDto(User user);

    User userRequestDtoToUser(RegisterUserDto registerUserRequestDto);


}

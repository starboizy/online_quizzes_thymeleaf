package dev.YB.online_quizzes.services;

import dev.YB.online_quizzes.dto.RegisterUserDto;
import dev.YB.online_quizzes.dto.UserDto;

public interface UserService  extends BaseService<UserDto,Long>{
    UserDto login(String email, String password);

    boolean register(RegisterUserDto userRegDto);
}

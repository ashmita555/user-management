package com.springboot.usermanagement.mapper;

import com.springboot.usermanagement.dto.UserDto;
import com.springboot.usermanagement.entity.User;
import org.springframework.stereotype.Component;

//@Component will automatically create Spring bean for this class
@Component

public class UserMapper {
    //converting user entity to user dto
    public UserDto toDto( User user){
        return new UserDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
    }
    //converting userDTo to user entity
    public User toEntity( UserDto userDto){
        return new User(
                userDto.id(),
                userDto.firstName(),
                userDto.lastName(),
                userDto.email()
        );
    }
}

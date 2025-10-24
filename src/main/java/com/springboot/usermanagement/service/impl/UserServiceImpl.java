package com.springboot.usermanagement.service.impl;

import com.springboot.usermanagement.dto.UserDto;
import com.springboot.usermanagement.entity.User;
import com.springboot.usermanagement.exception.ResourceNotFoundException;
import com.springboot.usermanagement.mapper.UserMapper;
import com.springboot.usermanagement.repository.UserRepository;
import com.springboot.usermanagement.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

/*@Service will mark it as service component ,
so that we keep service logic here and tells IOC container to make bean of this class*/
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    //constructor basesd dependency injection
    public UserServiceImpl(UserRepository userRepository,UserMapper userMapper){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }
    @Override
    public UserDto createUser(UserDto userDto){
        User user = userMapper.toEntity(userDto);
       User savedUser =  userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    @Override
    public UserDto getUserById(Long id){
        User user = userRepository.findById(id).
                orElseThrow(()-> new ResourceNotFoundException("User not found by ID" + id));
        return userMapper.toDto(user);
    }

    @Override
    public List<UserDto> getAllUsers(){
        List<User> users = userRepository.findAll();
        //converting list of user entity to into dtos
        return users.stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public  UserDto updateUser(Long id, UserDto userDto){
        //check id user exists in database
        User existingUser = userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found by ID" + id));
        existingUser.setFirstName(userDto.firstName());
        existingUser.setLastName(userDto.lastName());
        existingUser.setEmail(userDto.email());

        User updatedUser = userRepository.save(existingUser);
        return userMapper.toDto(updatedUser);
    }
    @Override
    public void deleteUser(Long id){
        User existingUser = userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found by Id" + id));
        userRepository.delete(existingUser);
    }


}

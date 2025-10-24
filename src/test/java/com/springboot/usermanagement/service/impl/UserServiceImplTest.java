package com.springboot.usermanagement.service.impl;

import com.springboot.usermanagement.dto.UserDto;
import com.springboot.usermanagement.entity.User;
import com.springboot.usermanagement.exception.ResourceNotFoundException;
import com.springboot.usermanagement.mapper.UserMapper;
import com.springboot.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Ye JUnit 5 ko Mockito ke saath use karne ke liye hai
class UserServiceImplTest {
    @Mock// UserRepository ko mock karte hain
    private UserRepository userRepository;

    @Mock// UserMapper ko mock karte hain
    private UserMapper userMapper;

    @InjectMocks// Mocked dependencies ko is class mein inject karte hain
    private UserServiceImpl userService;

    private User user;
    private UserDto userDto;

    @BeforeEach// Har test se pehle ye method run hoga
    void setUp(){
        user = new User(1L, "John", "Doe", "john@example.com");
        userDto = new UserDto(1L, "John", "Doe", "john@example.com");
    }

    @Test// Ye ek test method hai
    @DisplayName("Test for creating user")
    void testCreateUser() {
        // Arrange (Setup)
        // Jab userRepository.save(any(User.class)) call ho, to user return karo
        when(userRepository.save(any(User.class))).thenReturn(user);
        // Jab userMapper.toEntity(userDto) call ho, to user return karo
        when(userMapper.toEntity(any(UserDto.class))).thenReturn(user);
        // Jab userMapper.toDto(user) call ho, to userDto return karo
       when(userMapper.toDto(any(User.class))).thenReturn(userDto);
        // Act (Call the method)
         UserDto result = userService.createUser(userDto);
        // Assert (Verify the result)
        assertThat(result).isNotNull();
        assertThat(result.email()).isEqualTo("john@example.com");
        // Verify ki userRepository.save() aur userMapper.toDto() methods call hue hain
        verify(userRepository).save(any(User.class));
        verify(userMapper).toDto(user);
    }

    @Test
    @DisplayName("Test for getting user by ID - success scenario")
    void testGetUserById_Success() {
        // Given
        //userRepository.findById(1L) ko mock kiya gaya hai taaki yeh ek Optional object return kare jo user contain karta hai.
       /* 1L: Represents a valid user ID that exists in the mocked database.
                It is used to simulate a scenario where the getUserById method successfully retrieves a user. */
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        //userMapper.toDto(user) ko mock kiya gaya hai taaki yeh userDto return kare
        when(userMapper.toDto(user)).thenReturn(userDto);

        // When
        UserDto result = userService.getUserById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Test for getting user by ID - failure scenario")
    void testGetUserById_NotFound() {
        // Given
        //userRepository.findById(99L) ko mock kiya gaya hai taaki yeh Optional.empty() return kare.
        /*99L:
        Represents an invalid or non-existent user ID.
        It is used to simulate a scenario where the getUserById method fails to find a user and throws a ResourceNotFoundException */
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        //userService.getUserById(99L) method ko call karte waqt ResourceNotFoundException throw hone ki expectation rakhi gayi hai.
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.getUserById(99L);
        });
    }

    @Test
    @DisplayName("Test for getting all users")
    void testGetAllUsers() {
        // Given
        User user2 = new User(2L, "Jane", "Smith", "jane@example.com");
        List<User> users = List.of(user, user2);
        UserDto userDto2 = new UserDto(2L, "Jane", "Smith", "jane@example.com");

        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.toDto(user)).thenReturn(userDto);
        when(userMapper.toDto(user2)).thenReturn(userDto2);

        // When
        List<UserDto> result = userService.getAllUsers();

        // Then
        //Result ko check kiya gaya hai ki yeh null nahi hai.
        assertThat(result).isNotNull();
        //Return ki nayo list ka size verify kiya gaya hai ki yeh 2 hai, jo jo confirm karta hai ki dono users retrieve aur process hue.
        assertThat(result.size()).isEqualTo(2);
        //userRepository.findAll() method ko verify kiya gaya hai ki yeh ek baar call hua.
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Test for updating user")
    void testUpdateUser() {
        // Given
        UserDto updatedUserDto = new UserDto(1L, "Updated", "User", "updated@example.com");
        User updatedUser = new User(1L, "Updated", "User", "updated@example.com");

        //The userRepository.findById(1L) method is mocked to return an Optional containing the existing user object.
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        //The userRepository.save(any(User.class)) method is mocked to return the updatedUser object after saving.
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);
        //The userMapper.toDto(updatedUser) method is mocked to convert the updatedUser entity into the updatedUserDto.
        when(userMapper.toDto(updatedUser)).thenReturn(updatedUserDto);

        // When
        UserDto result = userService.updateUser(1L, updatedUserDto);

        // Then
        //The result is checked to ensure it is not null.
        assertThat(result).isNotNull();
        //The firstName, lastName, and email fields of the result are verified to match the updated values.
        assertThat(result.firstName()).isEqualTo("Updated");
        assertThat(result.lastName()).isEqualTo("User");
        assertThat(result.email()).isEqualTo("updated@example.com");
        //The userRepository.findById(1L) method is verified to have been called once to fetch the existing user.
        verify(userRepository).findById(1L);
        //The userRepository.save(user) method is verified to have been called to save the updated user.
        verify(userRepository).save(user);
    }


    @Test
    @DisplayName("Test for deleting user")
    void testDeleteUser() {
        // Given
        //Mocks userRepository.findById(1L) to return an Optional containing the user object, simulating that the user exists in the database.
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // When
        //Calls userService.deleteUser(1L) to delete the user with ID 1L.
        userService.deleteUser(1L);

        // Then
        //Verifies that userRepository.findById(1L) was called to fetch the user
        verify(userRepository).findById(1L);
        //Verifies that userRepository.delete(user) was called to delete the user.
        verify(userRepository).delete(user);
    }

    @Test
    @DisplayName("Test for deleting user - not found")
    void testDeleteUser_NotFound() {
        // Given
        //Mocks userRepository.findById(99L) to return Optional.empty(), simulating that the user does not exist.
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        //Calls userService.deleteUser(99L) and expects a ResourceNotFoundException to be thrown.
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.deleteUser(99L);
        });
        //Verifies that userRepository.findById(99L) was called.
        verify(userRepository).findById(99L);
        //Ensures userRepository.delete(any()) was never called since the user does not exist.
        verify(userRepository, never()).delete(any());
    }

}

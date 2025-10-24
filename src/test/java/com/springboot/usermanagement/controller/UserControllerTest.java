package com.springboot.usermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.usermanagement.dto.UserDto;
import com.springboot.usermanagement.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class) //  to load only the UserController and mock the dependencies.
public class UserControllerTest {
    @Autowired // injects MOckMvc(Simulates Http requests and verifies responses ) and ObjectMapper(Used for Json Serialization/deserialisation) beans
    private MockMvc mockMvc;

    @MockBean //to mock the UserService dependency.
    private UserService userService;

    @Autowired //JSON serialize/deserialize ke liye
    private ObjectMapper objectMapper;

    private UserDto userDto;

    @BeforeEach //Runs before each test method to set up common test data
    void setUp() {
        userDto = new UserDto(1L, "John", "Doe", "john@example.com");
    }

    @Test //Marks the method as a test case.
    @DisplayName("Test for creating a user")
    void testCreateUser() throws Exception {
        // Given : Mocks the createUser method of UserService to return a predefined userDto.
        when(userService.createUser(any(UserDto.class))).thenReturn(userDto);

        // When & Then :
//        Verifies the HTTP status is 201 Created.
//         Checks the JSON response for the expected id, firstName, lastName, and email.
//        Ensures the createUser method of UserService was called

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)//Specifies that the request body is in JSON format.
                        .content(objectMapper.writeValueAsString(userDto)))//Converts the userDto object into a JSON string using ObjectMapper and includes it as the request body.
                .andExpect(status().isCreated()) //Verifies that the HTTP response status is 201 Created, which is the expected status for a successful POST request.
                .andExpect(jsonPath("$.id").value(1)) //Asserts that the id field in the JSON response has the value 1.
                .andExpect(jsonPath("$.firstName").value("John")) //Asserts that the firstName field in the JSON response has the value "John"
                .andExpect(jsonPath("$.lastName").value("Doe"))//sserts that the lastName field in the JSON response has the value "Doe".
                .andExpect(jsonPath("$.email").value("john@example.com"));//Asserts that the email field in the JSON response has the value "john@example.com".

        verify(userService).createUser(any(UserDto.class));
    }
    @Test
    @DisplayName("Test for getting a user by ID")
    void testGetUserById() throws Exception {
        when(userService.getUserById(1L)).thenReturn(userDto);

        mockMvc.perform(get("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
        verify(userService).getUserById(1L);
    }

    @Test
    @DisplayName("Test for getting all users")
    void testGetAllUsers() throws Exception{
        //given
        when(userService.getAllUsers()).thenReturn(List.of(userDto));

        mockMvc.perform(get("/api/users")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[0].email").value("john@example.com"));
        verify(userService).getAllUsers();
    }

    @Test
    @DisplayName("Test for updating users")

   void testUpdateUsers() throws Exception{
        //given
        when(userService.updateUser(eq(1L),any(UserDto.class))).thenReturn(userDto);

        // when and Then
        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        verify(userService).updateUser(eq(1L),any(UserDto.class));

   }

   @Test
    @DisplayName("Test for deleting a user")
    void testDeleteUsers() throws Exception{
        //given
       doNothing().when(userService).deleteUser(1L);
       //when and then
       mockMvc.perform(delete("/api/users/1")
               .contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(content().string("user deleted successfully"));

       verify(userService).deleteUser(1L);

   }
}

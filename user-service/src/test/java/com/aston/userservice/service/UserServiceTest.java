package com.aston.userservice.service;

import com.aston.userservice.dto.UserRequestDto;
import com.aston.userservice.dto.UserResponseDto;
import com.aston.userservice.entity.User;
import com.aston.userservice.exception.UserNotFoundException;
import com.aston.userservice.mapper.UserMapper;
import com.aston.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserRequestDto requestDto;
    private UserResponseDto responseDto;

    @BeforeEach
    void setUp() {
        user = new User("Иван", "ivan@example.com", 25);
        user.setId(1L);
        user.setCreatedAt(LocalDateTime.now());

        requestDto = new UserRequestDto();
        requestDto.setName("Иван");
        requestDto.setEmail("ivan@example.com");
        requestDto.setAge(25);

        responseDto = new UserResponseDto(1L, "Иван", "ivan@example.com", 25, user.getCreatedAt());
    }

    @Test
    void shouldCreateUser() {
        when(userMapper.toEntity(requestDto)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponseDto(user)).thenReturn(responseDto);

        UserResponseDto result = userService.create(requestDto);

        assertNotNull(result);
        assertEquals("Иван", result.getName());
        verify(userRepository).save(user);
    }

    @Test
    void shouldFindUserById() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toResponseDto(user)).thenReturn(responseDto);

        UserResponseDto result = userService.findById(1L);

        assertEquals(1L, result.getId());
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findById(1L));
    }

    @Test
    void shouldFindAllUsers() {
        User user2 = new User("Мария", "maria@example.com", 22);
        user2.setId(2L);
        user2.setCreatedAt(LocalDateTime.now());
        when(userRepository.findAll()).thenReturn(List.of(user, user2));
        when(userMapper.toResponseDto(user)).thenReturn(responseDto);
        when(userMapper.toResponseDto(user2)).thenReturn(
                new UserResponseDto(2L, "Мария", "maria@example.com", 22, user2.getCreatedAt()));

        List<UserResponseDto> result = userService.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void shouldUpdateUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponseDto(user)).thenReturn(responseDto);

        UserResponseDto result = userService.update(1L, requestDto);

        assertNotNull(result);
        verify(userMapper).updateEntity(user, requestDto);
        verify(userRepository).save(user);
    }

    @Test
    void shouldDeleteUser() {
        when(userRepository.existsById(1L)).thenReturn(true);
        doNothing().when(userRepository).deleteById(1L);

        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeleteMissingUser() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.delete(99L));
    }
}
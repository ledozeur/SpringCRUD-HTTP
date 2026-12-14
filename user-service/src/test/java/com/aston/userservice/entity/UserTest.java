package com.aston.userservice.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserWithDefaultConstructor() {
        User user = new User();

        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getAge());
        assertNull(user.getCreatedAt());
    }

    @Test
    void shouldCreateUserWithAllFields() {
        String name = "Иван";
        String email = "ivan@example.com";
        Integer age = 25;

        User user = new User(name, email, age);

        assertNull(user.getId());
        assertEquals(name, user.getName());
        assertEquals(email, user.getEmail());
        assertEquals(age, user.getAge());
        assertNotNull(user.getCreatedAt());
    }

    @Test
    void shouldSetAndGetStringName() {
        User user = new User();
        user.setName("Петр");

        assertEquals("Петр", user.getName());
    }

    @Test
    void shouldSetAndGetStringEmail() {
        User user = new User();
        user.setEmail("petr@example.com");

        assertEquals("petr@example.com", user.getEmail());
    }

    @Test
    void shouldSetAndGetIntegerAge() {
        User user = new User();
        user.setAge(30);

        assertEquals(30, user.getAge());
    }

    @Test
    void shouldSetAndGetCreatedAt() {
        User user = new User();
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);

        assertEquals(now, user.getCreatedAt());
    }

    @Test
    void shouldSetAndGetId() {
        User user = new User();
        user.setId(1L);

        assertEquals(1L, user.getId());
    }

    @Test
    void shouldReturnToString() {
        User user = new User();
        user.setId(1L);
        user.setName("Иван");
        user.setEmail("ivan@example.com");
        user.setAge(25);
        user.setCreatedAt(LocalDateTime.of(2025, 1, 1, 0, 0, 0));

        String result = user.toString();

        assertTrue(result.contains("id=1"));
        assertTrue(result.contains("name=Иван"));
        assertTrue(result.contains("email=ivan@example.com"));
        assertTrue(result.contains("age=25"));
    }
}

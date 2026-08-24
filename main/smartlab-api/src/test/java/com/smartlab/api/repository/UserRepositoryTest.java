package com.smartlab.api.repository;

import com.smartlab.api.domain.Role;
import com.smartlab.api.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = {"spring.flyway.enabled=false", "spring.jpa.hibernate.ddl-auto=create-drop"})
class UserRepositoryTest {
    @Autowired
    private UserRepository users;

    @Test
    void findsUserByEmailIgnoringCase() {
        users.save(new User(UUID.randomUUID(), "Student", "student@example.edu", "hash", Role.STUDENT, null));

        assertThat(users.findByEmailIgnoreCase("STUDENT@EXAMPLE.EDU")).isPresent();
    }
}

package com.manideep.staybooking.repository;

import com.manideep.staybooking.TestContainerConfiguration;
import com.manideep.staybooking.entity.User;
import com.manideep.staybooking.entity.enums.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestContainerConfiguration.class)
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp(){
        user = User.builder()
                .name("Mani")
                .email("mani.cm@gmail.com")
                .password("Mani1234")
                .dateOfBirth(LocalDate.of(2003,8,20))
                .gender(Gender.MALE)
                .build();
    }

    @Test
    void testExistsByEmail_whenUserExists_thenReturnTrue() {
        // Arrange
        userRepository.save(user);
        // Act
        Boolean result = userRepository.existsByEmail(user.getEmail());
        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isTrue();
    }

    @Test
    void testExistsByEmail_whenUserNotExists_thenReturnFalse() {

        Boolean result = userRepository.existsByEmail(user.getEmail());

        assertThat(result).isNotNull();
        assertThat(result).isFalse();
    }

    @Test
    void findByEmail() {
    }
}
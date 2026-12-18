package com.knitqueue.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.knitqueue.entity.AppUser;
import com.knitqueue.repository.AppUserRepository;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class AppUserServiceImplTest {
    // Arrange: mock dependencies, real service
    private final AppUserRepository repo = mock(AppUserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final AppUserService service = new AppUserServiceImpl(repo, passwordEncoder);

    @Test
    void findByIdReturnsExistingUser() {
        // Arrange
        AppUser user = new AppUser(
                "jane@example.com","hash","Jane");
        when(repo.findById(1)).thenReturn(Optional.of(user));

        // Act
        AppUser result = service.findById(1);

        // Assert
        assertSame(user,result);
        verify(repo).findById(1);

    }

    @Test
    void findByIdThrowsExceptionWhenUserNotFound() {
        // Arrange
        when(repo.findById(1)).thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(NoSuchElementException.class, () -> service.findById(1));
        verify(repo).findById(1);
    }
}

package com.smartlab.api.security;

import com.smartlab.api.domain.Role;
import com.smartlab.api.domain.User;
import com.smartlab.api.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RefreshTokenServiceTest {
    @Test
    void consumesAndRevokesTheStoredHashedToken() {
        RefreshTokenRepository repository = mock(RefreshTokenRepository.class);
        RefreshTokenService service = new RefreshTokenService(repository, 7);
        User user = new User(UUID.randomUUID(), "Student", "student@example.test", "hash", Role.STUDENT, null);
        String raw = service.issue(user);
        ArgumentCaptor<com.smartlab.api.domain.RefreshToken> stored = ArgumentCaptor.forClass(com.smartlab.api.domain.RefreshToken.class);
        verify(repository).save(stored.capture());
        when(repository.findByTokenHashAndRevokedFalse(stored.getValue().getTokenHash())).thenReturn(Optional.of(stored.getValue()));

        assertThat(service.consume(raw)).isSameAs(user);
        assertThat(stored.getValue().isRevoked()).isTrue();
        assertThat(raw).isNotEqualTo(stored.getValue().getTokenHash());
    }
}

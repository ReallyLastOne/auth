package org.reallylastone.auth.user.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.reallylastone.auth.AuthApplication;
import org.reallylastone.auth.user.domain.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@ContextConfiguration(classes = AuthApplication.class)
class UserRepositoryIT {

    @Autowired
    private UserRepository repository;

    private User user(String id, String username) {
        User user = new User();
        user.setUserId(id);
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setCreatedBy("TEST");
        user.setCreatedAt(Instant.now());
        return repository.save(user);
    }

    @Test
    void markDeletedExcluding_softDeletesUsersNotInActiveList() {
        User kept = user("11111111-1111-1111-1111-111111111111", "kept");
        User removed = user("22222222-2222-2222-2222-222222222222", "removed");

        int updated = repository.markDeletedExcluding(List.of(kept.getUserId()), "TEST",
                Instant.now());

        assertThat(updated).isEqualTo(1);
        assertThat(repository.findByIdNotDeleted(kept.getUserId())).isPresent();
        assertThat(repository.findByIdNotDeleted(removed.getUserId())).isEmpty();
    }
}

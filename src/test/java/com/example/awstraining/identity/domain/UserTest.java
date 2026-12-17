package com.example.awstraining.identity.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies the basic business behavior of {@link User} without infrastructure dependencies.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
class UserTest {

    @Test
    void shouldRegisterAnActiveUser() {
        User user = User.register(UserRole.CUSTOMER, "Mehmet Aksit");

        assertThat(user.getRole()).isEqualTo(UserRole.CUSTOMER);
        assertThat(user.getDisplayName()).isEqualTo("Mehmet Aksit");
        assertThat(user.isActive()).isTrue();
    }

    @Test
    void shouldRejectABlankDisplayName() {
        assertThatThrownBy(() -> User.register(UserRole.CUSTOMER, "  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("displayName must not be blank");
    }

    @Test
    void shouldPreserveTheProfileWhenDeactivated() {
        User user = User.register(UserRole.SERVICE_PROFESSIONAL, "Alex Morgan");

        user.deactivate();

        assertThat(user.isActive()).isFalse();
        assertThat(user.getDisplayName()).isEqualTo("Alex Morgan");
    }
}

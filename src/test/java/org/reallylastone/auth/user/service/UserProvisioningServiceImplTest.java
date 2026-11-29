package org.reallylastone.auth.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reallylastone.auth.config.ApplicationProperties;
import org.reallylastone.auth.config.ApplicationProperties.Provisioning;
import org.reallylastone.auth.user.repository.UserRepository;
import org.reallylastone.auth.userrole.repository.UserRoleRepository;
import org.reallylastone.common.event.domain.dto.DataModificationEvent.DataModificationAction;
import org.reallylastone.common.event.service.EventMessageService;

@ExtendWith(MockitoExtension.class)
class UserProvisioningServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EventMessageService eventMessageService;
    @Mock
    private UserRoleRepository userRoleRepository;

    private static final String USER_ID = "11111111-1111-1111-1111-111111111111";

    private UserProvisioningServiceImpl service(List<String> defaultRoles) {
        var properties = new ApplicationProperties(new Provisioning(defaultRoles));
        return new UserProvisioningServiceImpl(userRepository, eventMessageService, properties,
                userRoleRepository);
    }

    @Test
    void provision_returnsFalse_whenUserAlreadyExists() {
        when(userRepository.insertIfAbsent(USER_ID, "jdoe", "jdoe@example.com")).thenReturn(0);

        boolean result = service(List.of()).provision(USER_ID, "jdoe", "jdoe@example.com");

        assertThat(result).isFalse();
        verify(userRoleRepository, never()).assignRoles(any(), any());
        verify(eventMessageService, never()).recordOutbox(any(), any(), any(), any(), any(), any());
    }

    @Test
    void provision_assignsDefaultRolesAndRecordsEvent_whenUserIsNew() {
        when(userRepository.insertIfAbsent(USER_ID, "jdoe", "jdoe@example.com")).thenReturn(1);

        boolean result = service(List.of("super_admin")).provision(USER_ID, "jdoe", "jdoe@example.com");

        assertThat(result).isTrue();
        verify(userRoleRepository).assignRoles(USER_ID, List.of("super_admin"));
        verify(eventMessageService).recordOutbox(eq("auth"), eq("users"), eq(USER_ID),
                eq(DataModificationAction.CREATED), isNull(), any());
    }

    @Test
    void provision_skipsRoleAssignment_whenNoDefaultRolesConfigured() {
        when(userRepository.insertIfAbsent(USER_ID, "jdoe", "jdoe@example.com")).thenReturn(1);

        boolean result = service(List.of()).provision(USER_ID, "jdoe", "jdoe@example.com");

        assertThat(result).isTrue();
        verify(userRoleRepository, never()).assignRoles(any(), any());
        verify(eventMessageService).recordOutbox(eq("auth"), eq("users"), eq(USER_ID),
                eq(DataModificationAction.CREATED), isNull(), any());
    }
}

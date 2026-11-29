package org.reallylastone.auth.userrole;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.reallylastone.auth.role.domain.dto.SimpleRoleReadDto;
import org.reallylastone.auth.userrole.domain.dto.UserRolesReadDto;
import org.reallylastone.auth.userrole.service.UserRoleService;
import org.reallylastone.common.config.GlobalControllerAdvice;
import org.reallylastone.common.i18n.MessageSourceConfig;
import org.reallylastone.common.i18n.Messages;
import org.reallylastone.common.model.GenericResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserRoleController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({MessageSourceConfig.class, Messages.class, GlobalControllerAdvice.class})
@ContextConfiguration(classes = UserRoleControllerTest.TestApplication.class)
class UserRoleControllerTest {

    @SpringBootApplication
    static class TestApplication {
    }

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private UserRoleService userRoleService;

    private static final String USER_ID = "11111111-1111-1111-1111-111111111111";

    @Test
    void getUserRoles_returnsAssignedAndAvailableRoles() throws Exception {
        var dto = new UserRolesReadDto(USER_ID, "jdoe", List.of(new SimpleRoleReadDto(1L, "admin")),
                List.of(new SimpleRoleReadDto(2L, "viewer")));
        when(userRoleService.get(USER_ID)).thenReturn(dto);

        mockMvc.perform(get("/api/auth/user-roles/" + USER_ID)).andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.username").value("jdoe"))
                .andExpect(jsonPath("$.assignedRoles[0].id").value(1))
                .andExpect(jsonPath("$.availableRoles[0].id").value(2));
    }

    @Test
    void updateUserRoles_returns200_withSuccessBody() throws Exception {
        when(userRoleService.update(eq(USER_ID), any()))
                .thenReturn(GenericResponse.success("Roles updated"));

        mockMvc.perform(put("/api/auth/user-roles/" + USER_ID).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"roleIds":[1,2]}
                        """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Roles updated"));
    }

    @Test
    void updateUserRoles_returns400_whenRoleIdsMissing() throws Exception {
        mockMvc.perform(put("/api/auth/user-roles/" + USER_ID).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {}
                        """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"));
    }
}

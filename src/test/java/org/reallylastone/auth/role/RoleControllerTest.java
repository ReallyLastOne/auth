package org.reallylastone.auth.role;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.reallylastone.auth.role.domain.dto.RoleReadDto;
import org.reallylastone.auth.role.service.RoleService;
import org.reallylastone.common.config.GlobalControllerAdvice;
import org.reallylastone.common.exception.BadRequestException;
import org.reallylastone.common.exception.ResourceNotFoundException;
import org.reallylastone.common.i18n.Messages;
import org.reallylastone.common.i18n.MessageSourceConfig;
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

@WebMvcTest(RoleController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({MessageSourceConfig.class, Messages.class, GlobalControllerAdvice.class})
@ContextConfiguration(classes = RoleControllerTest.TestApplication.class)
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RoleService roleService;

    @Test
    void getRole_returnsRoleBody() throws Exception {
        var dto = new RoleReadDto(1L, "admin", 0L, List.of());
        when(roleService.get(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/auth/roles/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.name").value("admin"))
                .andExpect(jsonPath("$.version").value(0))
                .andExpect(jsonPath("$.permissions").isEmpty());
    }

    @Test
    void getRole_returns404_whenRoleMissing() throws Exception {
        when(roleService.get(99L)).thenThrow(new ResourceNotFoundException("role.not.found"));

        mockMvc.perform(get("/api/auth/roles/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Role not found."));
    }

    @Test
    void createRole_returns201_whenValid() throws Exception {
        when(roleService.create(any()))
                .thenReturn(GenericResponse.successWithId("created", 5L));

        mockMvc.perform(post("/api/auth/roles").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Billing","permissionIds":[1,2]}
                """)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("created"))
                .andExpect(jsonPath("$.params.id").value(5));
    }

    @Test
    void createRole_returns400_whenNameBlank() throws Exception {
        mockMvc.perform(post("/api/auth/roles").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"","permissionIds":[1]}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message")
                        .value("An unexpected error occurred. Please try again later."));
    }

    @Test
    void createRole_returns400_whenServiceRejectsDuplicateName() throws Exception {
        when(roleService.create(any())).thenThrow(new BadRequestException("role.name.taken"));

        mockMvc.perform(post("/api/auth/roles").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Billing","permissionIds":[1]}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(
                        jsonPath("$.message").value("A role with this name already exists."));
    }

    @Test
    void deleteRole_returns200_andDelegatesToService() throws Exception {
        when(roleService.delete(1L)).thenReturn(GenericResponse.successWithId("deleted", 1L));

        mockMvc.perform(delete("/api/auth/roles/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("deleted"))
                .andExpect(jsonPath("$.params.id").value(1));
    }

    @SpringBootApplication
    static class TestApplication {
    }
}

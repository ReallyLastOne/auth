package org.reallylastone.auth.permission;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.reallylastone.auth.permission.domain.entity.VPermissionList;
import org.reallylastone.auth.permission.service.PermissionService;
import org.reallylastone.common.config.GlobalControllerAdvice;
import org.reallylastone.common.i18n.MessageSourceConfig;
import org.reallylastone.common.i18n.Messages;
import org.reallylastone.common.page.model.DataPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PermissionController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({MessageSourceConfig.class, Messages.class, GlobalControllerAdvice.class})
@ContextConfiguration(classes = PermissionControllerTest.TestApplication.class)
class PermissionControllerTest {

    @SpringBootApplication
    static class TestApplication {
    }

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private PermissionService permissionService;

    @Test
    void getPermissions_returnsPermissionList() throws Exception {
        VPermissionList permission = new VPermissionList();
        permission.setPermissionId(1L);
        permission.setName("roles:read:all");
        DataPage<VPermissionList> page = new DataPage<>(List.of(permission), 1, 1, 1, 20, 0, true, true);
        when(permissionService.find(any())).thenReturn(page);

        mockMvc.perform(get("/api/auth/permissions")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].permissionId").value(1))
                .andExpect(jsonPath("$.content[0].name").value("roles:read:all"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}

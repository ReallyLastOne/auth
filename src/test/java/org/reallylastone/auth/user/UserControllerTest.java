package org.reallylastone.auth.user;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.reallylastone.auth.user.domain.entity.VUserList;
import org.reallylastone.auth.user.service.UserService;
import org.reallylastone.common.config.GlobalControllerAdvice;
import org.reallylastone.common.i18n.MessageSourceConfig;
import org.reallylastone.common.i18n.Messages;
import org.reallylastone.common.page.model.DataPage;
import org.reallylastone.common.user.domain.dto.UserInfoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({MessageSourceConfig.class, Messages.class, GlobalControllerAdvice.class})
@ContextConfiguration(classes = UserControllerTest.TestApplication.class)
class UserControllerTest {

    @SpringBootApplication
    static class TestApplication {
    }

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private UserService userService;

    @Test
    void getCurrent_returnsUserInfo() throws Exception {
        when(userService.getCurrent())
                .thenReturn(new UserInfoDto("u1", "jdoe", List.of("roles:read:all")));

        mockMvc.perform(get("/api/auth/users/current")).andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("u1"))
                .andExpect(jsonPath("$.username").value("jdoe"))
                .andExpect(jsonPath("$.authorities[0]").value("roles:read:all"));
    }

    @Test
    void getUsers_returnsUserList() throws Exception {
        VUserList user = new VUserList();
        user.setUserId("u1");
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        DataPage<VUserList> page = new DataPage<>(List.of(user), 1, 1, 1, 20, 0, true, true);
        when(userService.find(any())).thenReturn(page);

        mockMvc.perform(get("/api/auth/users")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value("u1"))
                .andExpect(jsonPath("$.content[0].username").value("jdoe"));
    }
}

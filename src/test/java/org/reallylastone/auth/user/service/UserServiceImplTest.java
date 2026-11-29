package org.reallylastone.auth.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reallylastone.auth.user.domain.entity.VUserList;
import org.reallylastone.auth.user.repository.VUserListRepository;
import org.reallylastone.auth.utils.Permissions;
import org.reallylastone.common.page.model.DataPage;
import org.reallylastone.common.page.query.QueryPageRequest;
import org.reallylastone.common.page.service.PageService;
import org.reallylastone.common.utils.UserUtils;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private PageService pageService;
    @Mock
    private VUserListRepository vUserListRepository;

    private UserServiceImpl service;
    private MockedStatic<UserUtils> userUtils;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(pageService, vUserListRepository);
        userUtils = Mockito.mockStatic(UserUtils.class);
    }

    @AfterEach
    void tearDown() {
        userUtils.close();
    }

    @Test
    void find_setsCanEditFlags_fromCurrentUserAuthorities() {
        userUtils.when(() -> UserUtils.hasAuthority(Permissions.USER_ROLES_MODIFY_ALL))
                .thenReturn(true);
        userUtils.when(() -> UserUtils.hasAuthority(Permissions.USERS_MODIFY_ALL)).thenReturn(false);
        VUserList row = new VUserList();
        QueryPageRequest request = new QueryPageRequest();

        when(pageService.getPage(eq(request), eq(vUserListRepository), any(Consumer.class)))
                .thenAnswer(invocation -> {
                    Consumer<VUserList> customizer = invocation.getArgument(2);
                    customizer.accept(row);
                    return new DataPage<>(List.of(row), 1, 1, 1, 20, 0, true, true);
                });

        service.find(request);

        assertThat(row.isCanEditUserRoles()).isTrue();
        assertThat(row.isCanEdit()).isFalse();
    }
}

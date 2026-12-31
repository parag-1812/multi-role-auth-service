package com.foodapp.auth_service.config;

import com.foodapp.auth_service.UserRepository.UserRepository;
import com.foodapp.auth_service.UserService.UserService;
import com.foodapp.auth_service.model.Role;
import com.foodapp.auth_service.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class DemoAccountsTest {

    private static final String POSTGRES = "jdbc:postgresql://db:5432/auth_db";

    @Autowired
    private UserService userService;

    private final UserRepository users = mock(UserRepository.class);
    private final UserService service = mock(UserService.class);
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(UserRepository.class, () -> users)
            .withBean(UserService.class, () -> service)
            .withUserConfiguration(DemoAccounts.class);

    @Test
    void everyDemoAccountCanSignInLocally() {
        DemoAccounts.PUBLIC_ACCOUNTS.forEach((username, role) ->
                assertThat(userService.authenticate(username, DemoAccounts.PASSWORD).getRole()).isEqualTo(role));
        assertThat(userService.authenticate("admin", DemoAccounts.PASSWORD).getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void aRealDatabaseGetsNoneByDefault() {
        runner.withPropertyValues("spring.datasource.url=" + POSTGRES)
                .run(context -> assertThat(context).doesNotHaveBean(DemoAccounts.class));
    }

    @Test
    void aRealDatabaseNeverGetsTheAdmin() {
        when(users.findByUsername(anyString())).thenReturn(Optional.empty());
        runner.withPropertyValues("spring.datasource.url=" + POSTGRES, "demo.accounts.enabled=true")
                .run(context -> {
                    context.getBean(DemoAccounts.class).run(null);
                    verify(service).createUser("customer", DemoAccounts.PASSWORD, Role.USER);
                    verify(service).createUser("kitchen", DemoAccounts.PASSWORD, Role.KITCHEN);
                    verify(service, never()).createUser(anyString(), anyString(), eq(Role.ADMIN));
                });
    }

    @Test
    void existingAccountsAreLeftAlone() {
        when(users.findByUsername(anyString())).thenReturn(Optional.of(new User()));
        new DemoAccounts(users, service, POSTGRES).run(null);
        verify(service, never()).createUser(any(), any(), any());
    }

    @Test
    void aFailureDoesNotStopTheService() {
        when(users.findByUsername(anyString())).thenThrow(new IllegalStateException("database is down"));
        assertThatCode(() -> new DemoAccounts(users, service, POSTGRES).run(null)).doesNotThrowAnyException();
    }
}

package com.foodapp.auth_service.config;

import com.foodapp.auth_service.UserRepository.UserRepository;
import com.foodapp.auth_service.UserService.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@SpringBootTest
class DemoAccountsTest {

    @Autowired
    private UserService userService;

    @Test
    void demoAccountsCanSignInLocally() {
        DemoAccounts.ACCOUNTS.forEach((username, role) ->
                assertThat(userService.authenticate(username, DemoAccounts.PASSWORD).getRole()).isEqualTo(role));
    }

    @Test
    void realDatabasesNeverGetDemoAccounts() {
        ApplicationContextRunner runner = new ApplicationContextRunner()
                .withBean(UserRepository.class, () -> mock(UserRepository.class))
                .withBean(UserService.class, () -> mock(UserService.class))
                .withUserConfiguration(DemoAccounts.class);

        runner.withPropertyValues("spring.datasource.url=jdbc:postgresql://db:5432/auth_db")
                .run(context -> assertThat(context).doesNotHaveBean(DemoAccounts.class));
        runner.withPropertyValues("spring.datasource.url=jdbc:h2:mem:authdb")
                .run(context -> assertThat(context).hasSingleBean(DemoAccounts.class));
    }
}

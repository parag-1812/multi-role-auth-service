package com.foodapp.auth_service.config;

import com.foodapp.auth_service.UserRepository.UserRepository;
import com.foodapp.auth_service.UserService.UserService;
import com.foodapp.auth_service.model.Role;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Creates the accounts behind the login page's demo buttons.
 *
 * <p>Their password is public, so this only runs against the in-memory H2
 * database used for local development. A real database never gets them,
 * whichever profile is active.
 */
@Component
@ConditionalOnExpression("'${spring.datasource.url:}'.startsWith('jdbc:h2:mem:')")
public class DemoAccounts implements ApplicationRunner {

    static final String PASSWORD = "password123";
    static final Map<String, Role> ACCOUNTS = Map.of(
            "customer", Role.USER,
            "kitchen", Role.KITCHEN,
            "admin", Role.ADMIN);

    private final UserRepository userRepository;
    private final UserService userService;

    public DemoAccounts(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) {
        ACCOUNTS.forEach((username, role) -> {
            if (userRepository.findByUsername(username).isEmpty()) {
                userService.createUser(username, PASSWORD, role);
            }
        });
    }
}

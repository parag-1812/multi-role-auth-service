package com.foodapp.auth_service.config;

import com.foodapp.auth_service.UserRepository.UserRepository;
import com.foodapp.auth_service.UserService.UserService;
import com.foodapp.auth_service.model.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Creates the accounts behind the login page's demo buttons.
 *
 * <p>Their password is public. The in-memory H2 database used for local
 * development gets all of them. A real database gets none unless
 * {@code DEMO_ACCOUNTS_ENABLED=true}, and even then never the admin.
 */
@Component
@ConditionalOnExpression(
        "'${spring.datasource.url:}'.startsWith('jdbc:h2:mem:') or '${demo.accounts.enabled:false}' == 'true'")
public class DemoAccounts implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoAccounts.class);

    static final String PASSWORD = "password123";
    static final Map<String, Role> PUBLIC_ACCOUNTS = Map.of(
            "customer", Role.USER,
            "kitchen", Role.KITCHEN);
    static final String LOCAL_ADMIN = "admin";

    private final UserRepository userRepository;
    private final UserService userService;
    private final boolean inMemoryDatabase;

    public DemoAccounts(UserRepository userRepository, UserService userService,
                        @Value("${spring.datasource.url:}") String datasourceUrl) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.inMemoryDatabase = datasourceUrl.startsWith("jdbc:h2:mem:");
    }

    @Override
    public void run(ApplicationArguments args) {
        PUBLIC_ACCOUNTS.forEach(this::createIfMissing);
        if (inMemoryDatabase) {
            createIfMissing(LOCAL_ADMIN, Role.ADMIN);
        }
    }

    /** An existing account is left alone: it may belong to a real person. */
    private void createIfMissing(String username, Role role) {
        try {
            if (userRepository.findByUsername(username).isEmpty()) {
                userService.createUser(username, PASSWORD, role);
            }
        } catch (RuntimeException e) {
            // Demo data must never stop the service from starting.
            log.warn("Could not create demo account '{}'", username, e);
        }
    }
}

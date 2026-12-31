package com.foodapp.auth_service.UserService;

import com.foodapp.auth_service.Exceptions.InvalidCredentialsException;
import com.foodapp.auth_service.Exceptions.RoleNotAllowedException;
import com.foodapp.auth_service.Exceptions.UserNotFoundException;
import com.foodapp.auth_service.model.Role;
import com.foodapp.auth_service.model.User;
import com.foodapp.auth_service.UserRepository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Set;

@Service
public class UserService {

    /** Roles anyone may pick for themselves. An allow-list, so a new role stays private until added here. */
    private static final Set<Role> SELF_SERVICE_ROLES = EnumSet.of(Role.USER, Role.KITCHEN, Role.SUPPLIER);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Of UserService
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Public registration: the caller chooses the role, so it must be a self-service one. */
    public User signUp(String username, String rawPassword, Role role) {
        if (!SELF_SERVICE_ROLES.contains(role)) {
            throw new RoleNotAllowedException("You can sign up as a customer, kitchen or supplier only");
        }
        return createUser(username, rawPassword, role);
    }

    /** Creates any role, ADMIN included. For trusted code only, never for request data. */
    public User createUser(String username, String rawPassword, Role role) {
        String encodedPassword = passwordEncoder.encode(rawPassword);
        User user = new User(username, encodedPassword, role);
        return userRepository.save(user);
    }

    public User authenticate(String username, String rawPassword) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        return user;
    }
}

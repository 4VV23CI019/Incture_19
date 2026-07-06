package com.erasm.service.impl;

import com.erasm.dto.request.LoginRequest;
import com.erasm.dto.request.RegisterRequest;
import com.erasm.dto.response.AuthResponse;
import com.erasm.entity.Employee;
import com.erasm.entity.Role;
import com.erasm.entity.User;
import com.erasm.enums.RoleName;
import com.erasm.exception.DuplicateResourceException;
import com.erasm.exception.UserNotFoundException;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.RoleRepository;
import com.erasm.repository.UserRepository;
import com.erasm.security.JwtUtil;
import com.erasm.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + request.getEmail());
        }

        Role role = roleRepository.findByName(RoleName.valueOf(request.getRoleName().toUpperCase()))
                .orElseThrow(() -> new UserNotFoundException("Role not found: " + request.getRoleName()));

        User user = User.builder()
                .email(request.getEmail())
                // BCrypt-hash before persisting. The raw password is never logged or stored.
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .role(role)
                .build();
        user = userRepository.save(user);

        Employee employee = Employee.builder()
                .fullName(request.getFullName())
                .user(user)
                .build();
        employeeRepository.save(employee);

        // INFO log for account creation - no password/PII beyond email, which is the login identifier.
        log.info("New user registered: email={} role={}", user.getEmail(), role.getName());

        String token = jwtUtil.generateToken(user.getEmail(), role.getName().name());
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .email(user.getEmail())
                .role(role.getName().name())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Throws BadCredentialsException on failure -> handled centrally, logged at WARN in GlobalExceptionHandler.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.getEmail()));

        // Module: Logging Requirements -> INFO: User Login. Never log the password or resulting JWT.
        log.info("User login successful: email={}", user.getEmail());

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().getName().name());
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .email(user.getEmail())
                .role(user.getRole().getName().name())
                .build();
    }
}

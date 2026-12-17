package com.it_chhean.ecommerce.identity.application.service.impl;

import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.common.exception.UserAlreadyExistsException;
import com.it_chhean.ecommerce.identity.application.dto.IssuedRefreshToken;
import com.it_chhean.ecommerce.identity.application.dto.JwtProperties;
import com.it_chhean.ecommerce.identity.application.dto.request.LoginRequest;
import com.it_chhean.ecommerce.identity.application.dto.request.RegisterRequest;
import com.it_chhean.ecommerce.identity.application.dto.response.AuthResponse;
import com.it_chhean.ecommerce.identity.application.dto.response.UserResponse;
import com.it_chhean.ecommerce.identity.application.service.AuthService;
import com.it_chhean.ecommerce.identity.application.service.RefreshTokenService;
import com.it_chhean.ecommerce.identity.domain.model.Role;
import com.it_chhean.ecommerce.identity.domain.model.User;
import com.it_chhean.ecommerce.identity.domain.model.UserProfile;
import com.it_chhean.ecommerce.identity.domain.repository.RoleRepository;
import com.it_chhean.ecommerce.identity.domain.repository.UserRepository;
import com.it_chhean.ecommerce.identity.infrastructure.security.jwt.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final RoleRepository roleRepository;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            RoleRepository roleRepository,
            RefreshTokenService refreshTokenService,
            JwtService jwtService,
            JwtProperties jwtProperties
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.roleRepository = roleRepository;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Override
    @Transactional
    public UserResponse registerUseCase(RegisterRequest request) {

        String email = request.email();

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("email", email);
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException("username", request.username());
        }

        UserProfile profile = UserProfile.create(
                request.firstName(),
                request.lastName(),
                request.phoneNumber()
        );

        Role defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("System configuration error: Default role not found."));

        String passwordHash = passwordEncoder.encode(request.password());
        User newUser = User.register(
                request.username(),
                request.email(),
                passwordHash,
                defaultRole
        );
        newUser.updateProfile(profile);

        try {
            return userRepository.save(newUser);
        } catch (DataIntegrityViolationException e) {
            throw new UserAlreadyExistsException("Email or Username is already in use");
        }
    }

    @Override
    @Transactional
    public AuthResponse loginUseCase(LoginRequest request) {
        log.info("Authentication attempt");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String accessToken = jwtService.generateToken(userDetails);

        IssuedRefreshToken refresh = refreshTokenService.createForUser(user.getId());

        log.info("User authenticated successfully: {}", user.getId());

        return AuthResponse.of(
                accessToken,
                refresh.rawRefreshToken(),
                jwtProperties.accessTokenExpiration().toSeconds(),
                refresh.expiryAt());
    }
    @Override
    public void suspendUser(Long id) {
        User user = findUserById(id);
        user.suspend();
        userRepository.save(user);
    }

    @Override
    public void changeUserEmail(Long id, String newEmail) {
        User user = findUserById(id);
        user.changeEmail(newEmail);
        userRepository.save(user);
    }

    @Override
    public void verificationEmail(Long id, String userEmail) {
        User user = findUserById(id);
        if (userEmail == null || !user.getEmail().equalsIgnoreCase(userEmail.trim())) {
            throw new IllegalArgumentException("Email does not match the user account");
        }
        user.verifyEmail();
        userRepository.save(user);
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }
}

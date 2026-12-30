package com.taskflow.backend.auth;

import com.taskflow.backend.auth.dto.LoginRequest;
import com.taskflow.backend.auth.dto.RegisterRequest;
import com.taskflow.backend.user.UserRole;
import com.taskflow.backend.user.dto.UserResponse;
import com.taskflow.backend.exception.EmailNotAvailable;
import com.taskflow.backend.exception.UsernameNotAvailable;
import com.taskflow.backend.user.User;
import com.taskflow.backend.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;

    public AuthService(UserRepository userRepository, AuthenticationManager authenticationManager , PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public boolean isEmailTaken(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    public boolean isUsernameTaken(String username){
        return userRepository.findByUsername(username).isPresent();
    }

    public UserResponse createUser(RegisterRequest request) throws EmailNotAvailable, UsernameNotAvailable {
        if (isEmailTaken(request.email())){
            throw new EmailNotAvailable("Email is already taken");
        }
        if(isUsernameTaken(request.username())){
            throw new UsernameNotAvailable("Username is taken");
        }
        String hashedPassword = passwordEncoder.encode(request.password());



        User user = new User(
                request.username(),
                request.email(),
                hashedPassword,
                UserRole.USER,
                request.profilePicture());

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getProfilePicturePath(),
                savedUser.getCreatedAt()
                );
    }

    public String loginUser(LoginRequest request) {
        // 1. Authenticate the user
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.email(),
                                request.password()
                        )
                );
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();

        // 2. Get the authenticated user's identity
        String email = authentication.getName();



        // 3. Create JwtClaimsSet with sub, iat, exp
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(email)
                .issuedAt(now)
                .claim("roles", roles)
                .expiresAt(now.plus(30, ChronoUnit.MINUTES))
                .build();

        // 4. Sign the JWT using jwtEncoder
        JwsHeader headers = JwsHeader.with(MacAlgorithm.HS256)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(headers,claims)).getTokenValue();


    }




}
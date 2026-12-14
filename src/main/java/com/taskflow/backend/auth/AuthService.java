package com.taskflow.backend.auth;

import com.taskflow.backend.auth.dto.LoginRequest;
import com.taskflow.backend.auth.dto.RegisterRequest;
import com.taskflow.backend.user.dto.UserResponse;
import com.taskflow.backend.exception.EmailNotAvailable;
import com.taskflow.backend.exception.UsernameNotAvailable;
import com.taskflow.backend.user.User;
import com.taskflow.backend.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, AuthenticationManager authenticationManager ,PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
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
                request.profilePicture());

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getProfilePicturePath(),
                savedUser.getCreatedAt()
                );
    }

    public void loginUser(LoginRequest request) {

            // 1. Create a UsernamePasswordAuthenticationToken
            //    using request.email() and request.password()
            UsernamePasswordAuthenticationToken token = new
                    UsernamePasswordAuthenticationToken(
                            request.email(),
                            request.password());

            // 2. Pass the token to authenticationManager.authenticate()
            authenticationManager.authenticate(token);

    }




}
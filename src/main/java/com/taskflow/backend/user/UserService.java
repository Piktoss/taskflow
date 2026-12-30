package com.taskflow.backend.user;
import com.taskflow.backend.user.dto.UserResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }

//    @PreAuthorize("hasAnyRole('ADMIN')")
    public Optional<List<User>> getAllUsers(){
        return Optional.of(userRepository.findAll());
    }

//    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public UserResponse getUser(String email){
        Optional<User> user = userRepository.findByEmail(email);
        return new UserResponse(user.get().getId(),user.get().getUsername(),user.get().getProfilePicturePath(),user.get().getCreatedAt());
    }

}

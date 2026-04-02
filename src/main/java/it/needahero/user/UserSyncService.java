package it.needahero.user;

import it.needahero.common.exception.ResourceNotFoundException;
import it.needahero.common.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserSyncService {

    private final UserRepository userRepository;

    @Transactional
    public User syncUser() {
        String keycloakId = SecurityUtils.getKeycloakId();
        String email = SecurityUtils.getEmail();
        String firstName = SecurityUtils.getFirstName();
        String lastName = SecurityUtils.getLastName();

        return userRepository.findByKeycloakId(keycloakId)
                .map(user -> {
                    user.setEmail(email);
                    user.setFirstName(firstName);
                    user.setLastName(lastName);
                    return userRepository.save(user);
                })
                .orElseGet(() -> {
                    User user = new User();
                    user.setKeycloakId(keycloakId);
                    user.setEmail(email);
                    user.setFirstName(firstName);
                    user.setLastName(lastName);
                    user.setRole(UserRole.CUSTOMER);
                    return userRepository.save(user);
                });
    }

    @Transactional(readOnly = true)
    public User getCurrentUser() {
        String keycloakId = SecurityUtils.getKeycloakId();
        return userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found. Please sync first."));
    }

    @Transactional
    public User updateCurrentUser(UpdateUserRequest request) {
        User user = getCurrentUser();
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());
        return userRepository.save(user);
    }
}

package it.needahero.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserSyncService userSyncService;

    @PostMapping("/auth/sync")
    public ResponseEntity<UserResponse> syncUser() {
        User user = userSyncService.syncUser();
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping("/users/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        User user = userSyncService.getCurrentUser();
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PutMapping("/users/me")
    public ResponseEntity<UserResponse> updateCurrentUser(@Valid @RequestBody UpdateUserRequest request) {
        User user = userSyncService.updateCurrentUser(request);
        return ResponseEntity.ok(UserResponse.from(user));
    }
}

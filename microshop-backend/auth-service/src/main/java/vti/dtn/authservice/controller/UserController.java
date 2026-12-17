package vti.dtn.authservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import vti.dtn.authservice.common.request.ChangeRolesRequest;
import vti.dtn.authservice.common.response.UserResponse;
import vti.dtn.authservice.entity.AppUser;
import vti.dtn.authservice.repository.AppUserRepository;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final AppUserRepository users;

    @GetMapping("/api/users/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return users.findById(UUID.fromString(jwt.getSubject())).map(UserResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping("/api/admin/users")
    public List<UserResponse> all() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    @PutMapping("/api/admin/users/{id}/roles")
    @Transactional
    public UserResponse changeRoles(@PathVariable UUID id, @RequestBody @jakarta.validation.Valid ChangeRolesRequest request) {
        AppUser user = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        user.changeRoles(request.roles());
        // Token hien tai cua user van giu role cu toi khi het han (5 phut) -> stateless JWT trade-off.
        return UserResponse.from(user);
    }

}

package vti.dtn.authservice.common.response;

import vti.dtn.authservice.common.Role;
import vti.dtn.authservice.entity.AppUser;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserResponse(UUID id, String username, String displayName, String email, String avatarUrl,
                           String provider, Set<Role> roles, Instant createdAt, Instant lastLoginAt) {
    public static UserResponse from(AppUser u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getDisplayName(), u.getEmail(), u.getAvatarUrl(),
                u.getProvider().name(), u.getRoles(), u.getCreatedAt(), u.getLastLoginAt());
    }
}

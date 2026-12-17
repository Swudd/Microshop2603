package vti.dtn.authservice.service;

import jakarta.annotation.Nullable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import vti.dtn.authservice.common.Role;
import vti.dtn.authservice.config.AdminPolicy;
import vti.dtn.authservice.entity.AppUser;
import vti.dtn.authservice.repository.AppUserRepository;
import vti.dtn.authservice.common.AuthProvider;
import lombok.extern.slf4j.Slf4j;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class GithubOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    public static final String USER_ID_ATTRIBUTE = "microshop_user_id";

    private final OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
    private final AppUserRepository users;
    private final AdminPolicy adminPolicy;

    public GithubOAuth2UserService(AppUserRepository users, AdminPolicy adminPolicy) {
        this.users = users;
        this.adminPolicy = adminPolicy;
    }

    @Override
    public @Nullable OAuth2User loadUser (OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User github = delegate.loadUser(request);
        String githubId = String.valueOf(github.getAttributes().get("id"));
        String login = String.valueOf(github.getAttributes().get("login"));
        AppUser user = users.findByProviderAndProviderUserId(AuthProvider.GITHUB, githubId)
                .orElseGet(() -> {
                    var roles = adminPolicy.isAdminGithubLogin(login) ? EnumSet.of(Role.USER, Role.ADMIN) : EnumSet.of(Role.USER);
                    log.info("First GitHub login of '{}', create user with roles {}", login, roles);
                    return users.save(AppUser.github(uniqueUsername(login), githubId, roles));
                });

        user.updateProfile(
                (String) github.getAttributes().getOrDefault("name", login),
                (String) github.getAttributes().get("email"),
                (String) github.getAttributes().get("avatar_url"));

        user.markLogin();

        // Principal name = id noi bo cua user (xem TokenCustomizer).
        // Chi giu vai thuoc tinh, dung DefaultOAuth2User (kieu chuan) de serialize duoc vao oauth2_authorization.
        Map<String, Object> attributes = new HashMap<>();
        attributes.put(USER_ID_ATTRIBUTE, user.getId().toString());
        attributes.put("login", login);

        return new DefaultOAuth2User(
                user.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
                        .toList(),
                attributes,
                USER_ID_ATTRIBUTE);
    }
    /** Tranh trung voi tai khoan LOCAL cung ten (vd: GitHub user ten "admin"). */
    private String uniqueUsername(String login) {
        return users.existsByUsername(login) ? login + "-github" : login;
    }
}

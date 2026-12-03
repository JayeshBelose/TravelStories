package org.travel_stories.security.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.travel_stories.entity.user.User;
import org.travel_stories.exception.resource.ResourceNotFoundException;
import org.travel_stories.repository.user.UserRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthorizationService {

    private final UserRepository userRepository;

    /**
     * Returns the currently authenticated user.
     */
    public User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required.");
        }

        String email = (String) authentication.getPrincipal();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Authenticated user not found."));
    }

    /**
     * Returns the authenticated user, or empty for anonymous requests.
     */
    public java.util.Optional<User> findAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof String email)) {
            return java.util.Optional.empty();
        }

        return userRepository.findByEmail(email);
    }

    /**
     * Whether the current request carries ADMIN authority. Unauthenticated
     * requests are treated as non-admin. Mirrors the check applied to
     * /api/admin/** in SecurityConfig.
     */
    public boolean isCurrentUserAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    /**
     * Ensures that the authenticated user owns the resource.
     */
    public void verifyOwnership(UUID ownerUserId) {

        User authenticatedUser = getAuthenticatedUser();

        if (!authenticatedUser.getUserId().equals(ownerUserId)) {
            throw new AccessDeniedException(
                    "You are not authorized to perform this action."
            );
        }
    }
}
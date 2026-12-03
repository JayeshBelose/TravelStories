package org.travel_stories.service.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.travel_stories.dto.user.social.response.FollowResponseDto;
import org.travel_stories.dto.user.request.UserRequestDto;
import org.travel_stories.dto.user.response.UserResponseDto;
import org.travel_stories.entity.itinerary.Image;
import org.travel_stories.entity.itinerary.Itinerary;
import org.travel_stories.entity.itinerary.Thumbnail;
import org.travel_stories.entity.user.User;
import org.travel_stories.exception.auth.InvalidCredentialsException;
import org.travel_stories.exception.operation.InvalidOperationException;
import org.travel_stories.exception.resource.ResourceNotFoundException;
import org.travel_stories.repository.itinerary.ImageRepository;
import org.travel_stories.repository.itinerary.LikedItineraryRepository;
import org.travel_stories.repository.itinerary.SavedItineraryRepository;
import org.travel_stories.repository.itinerary.ThumbnailRepository;
import org.travel_stories.repository.token.PasswordResetTokenRepository;
import org.travel_stories.repository.user.FollowRepository;
import org.travel_stories.repository.user.ProfilePictureRepository;
import org.travel_stories.repository.user.UserRepository;
import org.travel_stories.security.auth.AuthorizationService;
import org.travel_stories.security.jwt.JwtUtil;
import org.travel_stories.service.auth.PasswordValidationService;
import org.travel_stories.service.auth.RefreshTokenService;
import org.travel_stories.service.storage.StorageService;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final LikedItineraryRepository likedItineraryRepository;
    private final SavedItineraryRepository savedItineraryRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final FollowRepository followRepository;
    private final JwtUtil jwtUtil;
    private final AuthorizationService authorizationService;
    private final PasswordValidationService passwordValidationService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final ImageRepository imageRepository;
    private final ThumbnailRepository thumbnailRepository;
    private final ProfilePictureRepository profilePictureRepository;
    private final StorageService storageService;

    private static final int USER_SEARCH_LIMIT = 20;


    public UserResponseDto map(User user) {

        UserResponseDto userResponseDto = new UserResponseDto();

        userResponseDto.setUserId(user.getUserId());
        userResponseDto.setUsername(user.getUsername());
        userResponseDto.setEmail(user.getEmail());
        userResponseDto.setRole(user.getRole());
        userResponseDto.setBio(user.getBio());
        userResponseDto.setCreatedAt(user.getCreatedAt());

        userResponseDto.setFollowersCount(
                followRepository.countFollowers(user.getUserId())
        );

        userResponseDto.setFollowingCount(
                followRepository.countFollowing(user.getUserId())
        );

        return userResponseDto;
    }

    public List<UserResponseDto> mapUsers(List<User> users) {

        if (users.isEmpty()) {
            return List.of();
        }

        List<UUID> userIds = users.stream()
                .map(User::getUserId)
                .toList();

        Map<UUID, Long> followersCount =
                followRepository.countFollowersByUserIds(userIds)
                        .stream()
                        .collect(Collectors.toMap(
                                row -> (UUID) row[0],
                                row -> (Long) row[1]
                        ));

        Map<UUID, Long> followingCount =
                followRepository.countFollowingByUserIds(userIds)
                        .stream()
                        .collect(Collectors.toMap(
                                row -> (UUID) row[0],
                                row -> (Long) row[1]
                        ));

        return users.stream()
                .map(user -> {

                    UserResponseDto dto = new UserResponseDto();

                    dto.setUserId(user.getUserId());
                    dto.setUsername(user.getUsername());
                    dto.setEmail(user.getEmail());
                    dto.setRole(user.getRole());
                    dto.setBio(user.getBio());
                    dto.setCreatedAt(user.getCreatedAt());

                    dto.setFollowersCount(
                            followersCount.getOrDefault(
                                    user.getUserId(),
                                    0L
                            )
                    );

                    dto.setFollowingCount(
                            followingCount.getOrDefault(
                                    user.getUserId(),
                                    0L
                            )
                    );

                    return dto;
                })
                .toList();
    }


    @Transactional
    public User createUser(
            String username,
            String email,
            String password
    ) {

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);

        passwordValidationService.validate(password);

        user.setPassword(
                passwordEncoder.encode(password)
        );

        User savedUser = userRepository.save(user);

        log.info(
                "User '{}' registered successfully",
                savedUser.getUsername()
        );

        return savedUser;
    }


    public UserResponseDto getUserById(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn(
                            "Failed to fetch user: user not found, userId={}",
                            userId
                    );

                    return new ResourceNotFoundException(
                            "User not found."
                    );
                });

        requireVisibleToViewer(user);

        return map(user);
    }


    public UserResponseDto getUserByName(String username) {

        User user = userRepository.findByUsername(username);

        if (user == null) {

            log.warn(
                    "Failed to fetch user by username: user not found, username={}",
                    username
            );

            throw new ResourceNotFoundException(
                    "User not found."
            );
        }

        requireVisibleToViewer(user);

        return map(user);
    }


    /**
     * Admin accounts are hidden from everyone except admins. A hidden account
     * is reported exactly like a missing one so it cannot be probed.
     */
    private void requireVisibleToViewer(User user) {

        if (user.isAdmin() && !authorizationService.isCurrentUserAdmin()) {

            log.warn(
                    "Non-admin viewer attempted to fetch a non-community account, userId={}",
                    user.getUserId()
            );

            throw new ResourceNotFoundException(
                    "User not found."
            );
        }
    }


    public List<UserResponseDto> getAllUsers() {

        List<User> users = authorizationService.isCurrentUserAdmin()
                ? userRepository.findAll()
                : userRepository.findAllNonAdmins();

        return mapUsers(users);
    }


    @Transactional
    public UserResponseDto updateUser(
            UserRequestDto userRequestDto,
            UUID userId
    ) {

        authorizationService.verifyOwnership(userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn(
                            "Failed to update user: user not found, userId={}",
                            userId
                    );

                    return new ResourceNotFoundException(
                            "User not found."
                    );
                });

        if (userRequestDto.getUsername() != null) {
            user.setUsername(userRequestDto.getUsername());
        }

        if (userRequestDto.getBio() != null) {
            user.setBio(userRequestDto.getBio());
        }

        log.info(
                "User {} updated profile",
                userId
        );

        return map(user);
    }


    public User authenticate(
            String email,
            String password
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {

                    log.warn(
                            "Failed login attempt: email not found, email={}",
                            email
                    );

                    return new InvalidCredentialsException(
                            "Invalid email or password"
                    );
                });

        try {
            if (!passwordEncoder.matches(password, user.getPassword())) {

                log.warn(
                        "Failed login attempt: invalid password, email={}",
                        email
                );

                throw new InvalidCredentialsException(
                        "Invalid email or password"
                );
            }

        } catch (IllegalArgumentException ex) {

            log.error(
                    "Stored password hash is invalid for userId={}",
                    user.getUserId()
            );

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        log.info(
                "User '{}' authenticated successfully",
                user.getUsername()
        );

        return user;
    }


    public List<FollowResponseDto> searchUsers(String query) {

        if (query == null || query.trim().isEmpty()) {

            return List.of();
        }


        List<User> users =
                userRepository.searchUsers(
                        query.trim(),
                        PageRequest.of(0, USER_SEARCH_LIMIT)
                );


        return users.stream()
                .map(user ->
                        new FollowResponseDto(
                                user.getUserId(),
                                user.getUsername()
                        )
                )
                .collect(Collectors.toList());
    }


    public String forgotPassword(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {

                    log.warn(
                            "Failed password reset request: user not found, email={}",
                            email
                    );

                    return new ResourceNotFoundException(
                            "User not found."
                    );
                });


        String token =
                jwtUtil.generateResetToken(
                        user.getUsername()
                );


        log.info(
                "Password reset token generated for user '{}'",
                user.getUsername()
        );


        return token;
    }


    @Transactional
    public void resetPassword(
            String token,
            String newPassword
    ) {

        jwtUtil.validateResetToken(token);


        String username =
                jwtUtil.extractUsernameFromResetToken(token);


        User user =
                userRepository.findByUsername(username);


        if (user == null) {

            log.warn(
                    "Failed password reset: user not found, username={}",
                    username
            );


            throw new ResourceNotFoundException(
                    "User not found."
            );
        }


        passwordValidationService.validate(newPassword);

        if (passwordEncoder.matches(newPassword, user.getPassword())) {

            log.warn(
                    "Password reset rejected: new password matches current password, userId={}",
                    user.getUserId()
            );

            throw new InvalidOperationException(
                    "New password must be different from the current password."
            );
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        log.info(
                "Password reset completed for user '{}'",
                user.getUsername()
        );
    }


    public boolean existsByEmail(String email) {

        return userRepository.existsByEmail(email);

    }

    public boolean existsByUsername(String username) {

        return userRepository.existsByUsername(username);

    }

    @Transactional
    public void deleteUser(UUID userId) {
        authorizationService.verifyOwnership(userId);
        refreshTokenService.deleteRefreshTokenByUserId(userId);
        passwordResetTokenRepository.deleteByUserUserId(userId);
        performUserDeletion(userId);
    }

    @Transactional
    public void deleteUserAsAdmin(UUID userId) {
        performUserDeletion(userId);
    }

    private void performUserDeletion(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn(
                            "Failed to delete user: user not found, userId={}",
                            userId
                    );

                    return new ResourceNotFoundException("User not found.");
                });

        likedItineraryRepository.deleteByUserUserId(userId);
        savedItineraryRepository.deleteByUserUserId(userId);
        followRepository.deleteByFollowerUserId(userId);
        followRepository.deleteByFollowingUserId(userId);

        deleteUserStoredFiles(user);

        userRepository.delete(user);

        log.info("User {} deleted", userId);
    }

    private void deleteUserStoredFiles(
            User user
    ) {

        /*
         * Delete profile picture.
         */
        profilePictureRepository
                .findByUserUserId(user.getUserId())
                .map(profilePicture -> profilePicture.getFilePath())
                .filter(filePath ->
                        filePath != null
                                && !filePath.isBlank()
                )
                .ifPresent(storageService::delete);

        /*
         * Delete itinerary images and thumbnails.
         */
        for (Itinerary itinerary : user.getItineraries()) {

            UUID itineraryId =
                    itinerary.getItineraryId();

            imageRepository
                    .findByItineraryId(itineraryId)
                    .stream()
                    .map(Image::getFilePath)
                    .filter(filePath ->
                            filePath != null
                                    && !filePath.isBlank()
                    )
                    .forEach(storageService::delete);

            thumbnailRepository
                    .findByItineraryItineraryId(itineraryId)
                    .map(Thumbnail::getFilePath)
                    .filter(filePath ->
                            filePath != null
                                    && !filePath.isBlank()
                    )
                    .ifPresent(storageService::delete);

            thumbnailRepository.deleteByItineraryItineraryId(itineraryId);
        }
    }

}
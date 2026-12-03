package org.travel_stories.repository.itinerary;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.travel_stories.entity.itinerary.Itinerary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ItineraryRepository extends JpaRepository<Itinerary, UUID> {

    List<Itinerary> findAllByTypeTypeId(Long typeId);

    @Query("SELECT i FROM Itinerary i WHERE i.createdBy.userId = :userId AND i.isPublic = true")
    Page<Itinerary> findPublicByCreatedByUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("""
        SELECT i FROM Itinerary i
        WHERE i.isPublic = true
        AND EXISTS (
            SELECT 1 FROM ItineraryMember m
            WHERE m.itinerary = i AND m.user.userId = :userId
        )
        """)
    Page<Itinerary> findPublicByMemberUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("""
        SELECT i FROM Itinerary i
        WHERE i.isPublic = true
        AND EXISTS (
            SELECT 1 FROM SavedItinerary s
            WHERE s.itinerary = i AND s.user.userId = :userId
        )
        """)
    Page<Itinerary> findPublicBySavedUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    Page<Itinerary> findAllByCreatedByUserId(
            UUID userId,
            Pageable pageable
    );

    @Query("""
        SELECT i
        FROM Itinerary i
        WHERE EXISTS (
            SELECT 1
            FROM ItineraryMember m
            WHERE m.itinerary = i
            AND m.user.userId = :userId
        )
        """)
    Page<Itinerary> findAllByMemberUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("""
        SELECT i
        FROM Itinerary i
        WHERE EXISTS (
            SELECT 1
            FROM SavedItinerary s
            WHERE s.itinerary = i
            AND s.user.userId = :userId
        )
        """)
    Page<Itinerary> findAllBySavedUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("""
                SELECT l.itinerary
                FROM LikedItinerary l
                GROUP BY l.itinerary
                ORDER BY COUNT(l) DESC
            """)
    List<Itinerary> findMostLikedItineraries();

    @Query("""
                SELECT s.itinerary
                FROM SavedItinerary s
                GROUP BY s.itinerary
                ORDER BY COUNT(s) DESC
            """)
    List<Itinerary> findMostSavedItineraries();

    List<Itinerary> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(i) FROM Itinerary i WHERE DATE(i.createdAt) = :date")
    long countByCreatedAt(@Param("date") LocalDate date);

    @Query("""
            SELECT i FROM Itinerary i
            WHERE
            (
                :search IS NULL OR :search = '' OR
                LOWER(i.title) LIKE LOWER(CONCAT('%', :search, '%')) OR
                LOWER(i.place) LIKE LOWER(CONCAT('%', :search, '%')) OR
                LOWER(i.createdBy.username) LIKE LOWER(CONCAT('%', :search, '%'))
            )
            AND
            (
                :filter = 'ALL' OR
                (:filter = 'PUBLIC' AND i.isPublic = true) OR
                (:filter = 'PRIVATE' AND i.isPublic = false)
            )
            AND
            (
                :type = 'all' OR LOWER(i.type.name) = LOWER(:type)
            )
            """)
    Page<Itinerary> searchItinerariesAdmin(@Param("search") String search, @Param("filter") String filter, @Param("type") String type, Pageable pageable);

    @Query("""
            SELECT i FROM Itinerary i
            WHERE i.isPublic = true
            AND (
                LOWER(i.title) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(i.place) LIKE LOWER(CONCAT('%', :search, '%'))
            )
            AND (:type = 'all' OR LOWER(i.type.name) = LOWER(:type))
            """)
    Page<Itinerary> searchItineraries(@Param("search") String search, @Param("type") String type, Pageable pageable);

}

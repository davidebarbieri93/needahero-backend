package it.needahero.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    boolean existsByJobRequestIdAndReviewerId(UUID jobRequestId, UUID reviewerId);
    Page<Review> findByHeroId(UUID heroId, Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.hero.id = :heroId")
    Double averageRatingByHeroId(UUID heroId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.hero.id = :heroId")
    long countByHeroId(UUID heroId);
}

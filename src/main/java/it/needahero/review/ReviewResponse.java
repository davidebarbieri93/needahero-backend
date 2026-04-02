package it.needahero.review;

import it.needahero.user.UserSummary;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class ReviewResponse {
    private UUID id;
    private UUID jobId;
    private String jobTitle;
    private UserSummary reviewer;
    private UserSummary hero;
    private int rating;
    private String comment;
    private Instant createdAt;

    public static ReviewResponse from(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .jobId(review.getJobRequest().getId())
                .jobTitle(review.getJobRequest().getTitle())
                .reviewer(UserSummary.from(review.getReviewer()))
                .hero(UserSummary.from(review.getHero()))
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}

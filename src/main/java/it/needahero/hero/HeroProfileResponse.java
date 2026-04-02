package it.needahero.hero;

import it.needahero.category.SkillResponse;
import it.needahero.user.HeroProfile;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class HeroProfileResponse {
    private UUID id;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String email;
    private String avatarUrl;
    private String headline;
    private String bio;
    private String city;
    private String province;
    private BigDecimal hourlyRate;
    private List<SkillResponse> skills;
    private double averageRating;
    private int totalReviews;
    private int completedJobs;
    private Boolean stripeOnboardingComplete;
    private Instant createdAt;

    public static HeroProfileResponse from(HeroProfile profile, boolean includeStripeStatus) {
        HeroProfileResponseBuilder builder = HeroProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .firstName(profile.getUser().getFirstName())
                .lastName(profile.getUser().getLastName())
                .email(profile.getUser().getEmail())
                .avatarUrl(profile.getUser().getAvatarUrl())
                .headline(profile.getHeadline())
                .bio(profile.getBio())
                .city(profile.getCity())
                .province(profile.getProvince())
                .hourlyRate(profile.getHourlyRate())
                .skills(profile.getSkills().stream().map(SkillResponse::from).toList())
                .averageRating(profile.getAverageRating())
                .totalReviews(profile.getTotalReviews())
                .completedJobs(profile.getCompletedJobs())
                .createdAt(profile.getCreatedAt());

        if (includeStripeStatus) {
            builder.stripeOnboardingComplete(profile.isStripeOnboardingComplete());
        }

        return builder.build();
    }
}

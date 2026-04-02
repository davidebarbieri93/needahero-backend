package it.needahero.hero;

import it.needahero.category.SkillResponse;
import it.needahero.user.HeroProfile;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class HeroSearchResponse {
    private UUID userId;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private String headline;
    private String city;
    private String province;
    private BigDecimal hourlyRate;
    private List<SkillResponse> skills;
    private double averageRating;
    private int totalReviews;
    private int completedJobs;

    public static HeroSearchResponse from(HeroProfile profile) {
        return HeroSearchResponse.builder()
                .userId(profile.getUser().getId())
                .firstName(profile.getUser().getFirstName())
                .lastName(profile.getUser().getLastName())
                .avatarUrl(profile.getUser().getAvatarUrl())
                .headline(profile.getHeadline())
                .city(profile.getCity())
                .province(profile.getProvince())
                .hourlyRate(profile.getHourlyRate())
                .skills(profile.getSkills().stream().map(SkillResponse::from).toList())
                .averageRating(profile.getAverageRating())
                .totalReviews(profile.getTotalReviews())
                .completedJobs(profile.getCompletedJobs())
                .build();
    }
}

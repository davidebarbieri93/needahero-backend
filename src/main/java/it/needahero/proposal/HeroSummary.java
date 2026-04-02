package it.needahero.proposal;

import it.needahero.user.User;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class HeroSummary {
    private UUID userId;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private String headline;
    private double averageRating;
    private int completedJobs;

    public static HeroSummary from(User hero) {
        HeroSummaryBuilder builder = HeroSummary.builder()
                .userId(hero.getId())
                .firstName(hero.getFirstName())
                .lastName(hero.getLastName())
                .avatarUrl(hero.getAvatarUrl());

        if (hero.getHeroProfile() != null) {
            builder.headline(hero.getHeroProfile().getHeadline())
                   .averageRating(hero.getHeroProfile().getAverageRating())
                   .completedJobs(hero.getHeroProfile().getCompletedJobs());
        }
        return builder.build();
    }
}

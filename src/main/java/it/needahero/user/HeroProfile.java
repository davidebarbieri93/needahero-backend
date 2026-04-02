package it.needahero.user;

import it.needahero.category.Skill;
import it.needahero.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "hero_profiles")
@Getter
@Setter
@NoArgsConstructor
public class HeroProfile extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String headline;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String bio;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String province;

    @Column(name = "hourly_rate", precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Column(name = "stripe_account_id")
    private String stripeAccountId;

    @Column(name = "stripe_onboarding_complete", nullable = false)
    private boolean stripeOnboardingComplete;

    @Column(name = "average_rating", nullable = false)
    private double averageRating;

    @Column(name = "total_reviews", nullable = false)
    private int totalReviews;

    @Column(name = "completed_jobs", nullable = false)
    private int completedJobs;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "hero_profile_skills",
            joinColumns = @JoinColumn(name = "hero_profile_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills = new HashSet<>();
}

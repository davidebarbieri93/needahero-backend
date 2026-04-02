package it.needahero.hero;

import it.needahero.user.HeroProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface HeroProfileRepository extends JpaRepository<HeroProfile, UUID>, JpaSpecificationExecutor<HeroProfile> {
    Optional<HeroProfile> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}

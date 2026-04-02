package it.needahero.hero;

import it.needahero.category.Skill;
import it.needahero.category.SkillRepository;
import it.needahero.common.exception.BusinessRuleException;
import it.needahero.common.exception.ResourceNotFoundException;
import it.needahero.user.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HeroService {

    private final HeroProfileRepository heroProfileRepository;
    private final SkillRepository skillRepository;
    private final UserSyncService userSyncService;
    private final UserRepository userRepository;

    @Transactional
    public HeroProfile createHeroProfile(CreateHeroProfileRequest request) {
        User user = userSyncService.getCurrentUser();

        if (heroProfileRepository.existsByUserId(user.getId())) {
            throw new BusinessRuleException("Hero profile already exists", HttpStatus.CONFLICT);
        }

        HeroProfile profile = new HeroProfile();
        profile.setHeadline(request.getHeadline());
        profile.setBio(request.getBio());
        profile.setCity(request.getCity());
        profile.setProvince(request.getProvince());
        profile.setHourlyRate(request.getHourlyRate());
        profile.setUser(user);

        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            List<Skill> skills = skillRepository.findByIdIn(request.getSkillIds());
            profile.setSkills(new HashSet<>(skills));
        }

        // Upgrade user role to HERO
        user.setRole(UserRole.HERO);
        user.setHeroProfile(profile);
        userRepository.save(user);

        return heroProfileRepository.save(profile);
    }

    @Transactional
    public HeroProfile updateHeroProfile(UpdateHeroProfileRequest request) {
        User user = userSyncService.getCurrentUser();
        HeroProfile profile = heroProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Hero profile not found"));

        if (request.getHeadline() != null) profile.setHeadline(request.getHeadline());
        if (request.getBio() != null) profile.setBio(request.getBio());
        if (request.getCity() != null) profile.setCity(request.getCity());
        if (request.getProvince() != null) profile.setProvince(request.getProvince());
        if (request.getHourlyRate() != null) profile.setHourlyRate(request.getHourlyRate());
        if (request.getSkillIds() != null) {
            List<Skill> skills = skillRepository.findByIdIn(request.getSkillIds());
            profile.setSkills(new HashSet<>(skills));
        }

        return heroProfileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public HeroProfile getOwnProfile() {
        User user = userSyncService.getCurrentUser();
        return heroProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Hero profile not found"));
    }

    @Transactional(readOnly = true)
    public HeroProfile getHeroProfileByUserId(UUID userId) {
        return heroProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hero profile not found for user " + userId));
    }

    @Transactional(readOnly = true)
    public Page<HeroProfile> searchHeroes(UUID categoryId, List<UUID> skillIds, String city, String province,
                                           Double minRating, String search, String sort, String direction,
                                           int page, int size) {
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = sort != null ? sort : "averageRating";
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortField));
        return heroProfileRepository.findAll(
                HeroSpecification.withFilters(categoryId, skillIds, city, province, minRating, search),
                pageable
        );
    }
}

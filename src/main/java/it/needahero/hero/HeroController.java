package it.needahero.hero;

import it.needahero.common.dto.PagedResponse;
import it.needahero.user.HeroProfile;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class HeroController {

    private final HeroService heroService;
    private final StripeConnectService stripeConnectService;

    @GetMapping("/heroes")
    public ResponseEntity<PagedResponse<HeroSearchResponse>> searchHeroes(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) List<UUID> skillIds,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "averageRating") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<HeroProfile> heroes = heroService.searchHeroes(categoryId, skillIds, city, province,
                minRating, search, sort, direction, page, size);
        return ResponseEntity.ok(PagedResponse.from(heroes, HeroSearchResponse::from));
    }

    @GetMapping("/heroes/{heroId}")
    public ResponseEntity<HeroProfileResponse> getHeroProfile(@PathVariable UUID heroId) {
        HeroProfile profile = heroService.getHeroProfileByUserId(heroId);
        return ResponseEntity.ok(HeroProfileResponse.from(profile, false));
    }

    @GetMapping("/heroes/profile")
    public ResponseEntity<HeroProfileResponse> getOwnHeroProfile() {
        HeroProfile profile = heroService.getOwnProfile();
        return ResponseEntity.ok(HeroProfileResponse.from(profile, true));
    }

    @PostMapping("/heroes/profile")
    public ResponseEntity<HeroProfileResponse> createHeroProfile(@Valid @RequestBody CreateHeroProfileRequest request) {
        HeroProfile profile = heroService.createHeroProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(HeroProfileResponse.from(profile, true));
    }

    @PutMapping("/heroes/profile")
    public ResponseEntity<HeroProfileResponse> updateHeroProfile(@Valid @RequestBody UpdateHeroProfileRequest request) {
        HeroProfile profile = heroService.updateHeroProfile(request);
        return ResponseEntity.ok(HeroProfileResponse.from(profile, true));
    }

    @PostMapping("/heroes/stripe/onboard")
    public ResponseEntity<StripeOnboardResponse> startStripeOnboarding(@Valid @RequestBody StripeOnboardRequest request) {
        String url = stripeConnectService.createOnboardingLink(request.getReturnUrl(), request.getRefreshUrl());
        return ResponseEntity.ok(new StripeOnboardResponse(url));
    }

    @GetMapping("/heroes/stripe/status")
    public ResponseEntity<StripeStatusResponse> getStripeStatus() {
        return ResponseEntity.ok(stripeConnectService.getOnboardingStatus());
    }
}

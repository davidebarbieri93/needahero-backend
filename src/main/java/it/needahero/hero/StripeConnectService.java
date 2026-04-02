package it.needahero.hero;

import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import it.needahero.common.exception.BusinessRuleException;
import it.needahero.user.HeroProfile;
import it.needahero.user.UserSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripeConnectService {

    private final HeroProfileRepository heroProfileRepository;
    private final UserSyncService userSyncService;
    private final HeroService heroService;

    @Transactional
    public String createOnboardingLink(String returnUrl, String refreshUrl) {
        HeroProfile profile = heroService.getOwnProfile();

        try {
            String accountId = profile.getStripeAccountId();
            if (accountId == null) {
                AccountCreateParams params = AccountCreateParams.builder()
                        .setType(AccountCreateParams.Type.EXPRESS)
                        .setEmail(profile.getUser().getEmail())
                        .build();
                Account account = Account.create(params);
                accountId = account.getId();
                profile.setStripeAccountId(accountId);
                heroProfileRepository.save(profile);
            }

            AccountLinkCreateParams linkParams = AccountLinkCreateParams.builder()
                    .setAccount(accountId)
                    .setRefreshUrl(refreshUrl)
                    .setReturnUrl(returnUrl)
                    .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
                    .build();
            AccountLink link = AccountLink.create(linkParams);
            return link.getUrl();

        } catch (StripeException e) {
            log.error("Stripe onboarding error", e);
            throw new BusinessRuleException("Failed to create Stripe onboarding link: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public StripeStatusResponse getOnboardingStatus() {
        HeroProfile profile = heroService.getOwnProfile();

        if (profile.getStripeAccountId() == null) {
            return StripeStatusResponse.builder()
                    .hasAccount(false)
                    .chargesEnabled(false)
                    .payoutsEnabled(false)
                    .onboardingComplete(false)
                    .build();
        }

        try {
            Account account = Account.retrieve(profile.getStripeAccountId());
            boolean complete = Boolean.TRUE.equals(account.getChargesEnabled())
                    && Boolean.TRUE.equals(account.getPayoutsEnabled());

            if (complete && !profile.isStripeOnboardingComplete()) {
                profile.setStripeOnboardingComplete(true);
                heroProfileRepository.save(profile);
            }

            return StripeStatusResponse.builder()
                    .hasAccount(true)
                    .chargesEnabled(Boolean.TRUE.equals(account.getChargesEnabled()))
                    .payoutsEnabled(Boolean.TRUE.equals(account.getPayoutsEnabled()))
                    .onboardingComplete(complete)
                    .build();

        } catch (StripeException e) {
            log.error("Error retrieving Stripe account", e);
            throw new BusinessRuleException("Failed to retrieve Stripe account status");
        }
    }
}

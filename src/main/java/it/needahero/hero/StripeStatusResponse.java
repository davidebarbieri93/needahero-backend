package it.needahero.hero;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StripeStatusResponse {
    private boolean hasAccount;
    private boolean chargesEnabled;
    private boolean payoutsEnabled;
    private boolean onboardingComplete;
}

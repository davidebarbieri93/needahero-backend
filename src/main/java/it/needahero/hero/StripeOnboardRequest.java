package it.needahero.hero;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StripeOnboardRequest {
    @NotBlank
    private String returnUrl;
    @NotBlank
    private String refreshUrl;
}

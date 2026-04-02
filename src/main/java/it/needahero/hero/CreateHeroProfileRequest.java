package it.needahero.hero;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class CreateHeroProfileRequest {

    @NotBlank
    @Size(min = 5, max = 200)
    private String headline;

    @NotBlank
    @Size(min = 20, max = 2000)
    private String bio;

    @NotBlank
    @Size(max = 100)
    private String city;

    @NotBlank
    @Size(max = 100)
    private String province;

    @DecimalMin("0")
    private BigDecimal hourlyRate;

    @Size(max = 20)
    private Set<UUID> skillIds;
}

package it.needahero.hero;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class UpdateHeroProfileRequest {

    @Size(min = 5, max = 200)
    private String headline;

    @Size(min = 20, max = 2000)
    private String bio;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String province;

    @DecimalMin("0")
    private BigDecimal hourlyRate;

    @Size(max = 20)
    private Set<UUID> skillIds;
}

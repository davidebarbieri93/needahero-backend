package it.needahero.job;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class UpdateJobRequest {

    @Size(min = 5, max = 200)
    private String title;

    @Size(min = 20, max = 4000)
    private String description;

    private UUID categoryId;

    @Size(max = 10)
    private Set<UUID> skillIds;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String province;

    private Boolean remote;

    @DecimalMin("0")
    private BigDecimal budgetMin;

    @DecimalMin("0")
    private BigDecimal budgetMax;
}

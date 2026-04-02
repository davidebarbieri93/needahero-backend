package it.needahero.proposal;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateProposalRequest {

    @NotBlank
    @Size(min = 50, max = 3000)
    private String coverLetter;

    @NotNull
    @DecimalMin("1")
    private BigDecimal proposedPrice;

    @Min(1)
    private Integer estimatedDays;
}

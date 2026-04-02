package it.needahero.payment;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class PaymentIntentResponse {
    private UUID paymentId;
    private String clientSecret;
    private BigDecimal amount;
    private BigDecimal platformFee;
    private BigDecimal heroAmount;
    private String currency;
}

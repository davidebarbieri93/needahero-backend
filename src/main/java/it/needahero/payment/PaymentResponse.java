package it.needahero.payment;

import it.needahero.user.UserSummary;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class PaymentResponse {
    private UUID id;
    private UUID jobId;
    private UserSummary customer;
    private UserSummary hero;
    private BigDecimal amount;
    private BigDecimal platformFee;
    private BigDecimal heroAmount;
    private String currency;
    private PaymentStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    public static PaymentResponse from(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .jobId(payment.getJobRequest().getId())
                .customer(UserSummary.from(payment.getCustomer()))
                .hero(UserSummary.from(payment.getHero()))
                .amount(payment.getAmount())
                .platformFee(payment.getPlatformFee())
                .heroAmount(payment.getHeroAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}

package it.needahero.payment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByJobRequestId(UUID jobRequestId);
    Optional<Payment> findByStripePaymentIntentId(String paymentIntentId);
    boolean existsByJobRequestId(UUID jobRequestId);
    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);
    long count();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status IN ('ESCROW_HELD', 'RELEASED')")
    BigDecimal sumTotalRevenue();

    @Query("SELECT COALESCE(SUM(p.platformFee), 0) FROM Payment p WHERE p.status IN ('ESCROW_HELD', 'RELEASED')")
    BigDecimal sumTotalPlatformFees();
}

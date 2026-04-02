package it.needahero.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/payments/jobs/{jobId}/intent")
    public ResponseEntity<PaymentIntentResponse> createPaymentIntent(@PathVariable UUID jobId) {
        PaymentIntentResponse response = paymentService.createPaymentIntent(jobId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/payments/jobs/{jobId}")
    public ResponseEntity<PaymentResponse> getPaymentForJob(@PathVariable UUID jobId) {
        Payment payment = paymentService.getPaymentForJob(jobId);
        return ResponseEntity.ok(PaymentResponse.from(payment));
    }
}

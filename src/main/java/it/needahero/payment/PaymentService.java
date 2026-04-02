package it.needahero.payment;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Transfer;
import it.needahero.common.exception.BusinessRuleException;
import it.needahero.common.exception.ResourceNotFoundException;
import it.needahero.config.StripeConfig;
import it.needahero.hero.HeroProfileRepository;
import it.needahero.job.JobRequest;
import it.needahero.job.JobService;
import it.needahero.job.JobStatus;
import it.needahero.proposal.Proposal;
import it.needahero.proposal.ProposalRepository;
import it.needahero.user.HeroProfile;
import it.needahero.user.User;
import it.needahero.user.UserSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final JobService jobService;
    private final ProposalRepository proposalRepository;
    private final HeroProfileRepository heroProfileRepository;
    private final StripeService stripeService;
    private final StripeConfig stripeConfig;
    private final UserSyncService userSyncService;

    @Transactional
    public PaymentIntentResponse createPaymentIntent(UUID jobId) {
        User customer = userSyncService.getCurrentUser();
        JobRequest job = jobService.getJobById(jobId);

        if (!job.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessRuleException("Only the job owner can create a payment", HttpStatus.FORBIDDEN);
        }
        if (job.getStatus() != JobStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Job must be IN_PROGRESS to create payment");
        }
        if (paymentRepository.existsByJobRequestId(jobId)) {
            throw new BusinessRuleException("Payment already exists for this job", HttpStatus.CONFLICT);
        }
        if (job.getAcceptedProposalId() == null) {
            throw new BusinessRuleException("No accepted proposal for this job");
        }

        Proposal acceptedProposal = proposalRepository.findById(job.getAcceptedProposalId())
                .orElseThrow(() -> new ResourceNotFoundException("Accepted proposal not found"));
        User hero = acceptedProposal.getHero();
        BigDecimal amount = acceptedProposal.getProposedPrice();
        BigDecimal platformFee = amount.multiply(BigDecimal.valueOf(stripeConfig.getPlatformCommissionRate()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal heroAmount = amount.subtract(platformFee);

        try {
            long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();
            String transferGroup = "job_" + jobId;
            PaymentIntent intent = stripeService.createPaymentIntent(amountInCents, "eur", transferGroup);

            Payment payment = new Payment();
            payment.setAmount(amount);
            payment.setPlatformFee(platformFee);
            payment.setHeroAmount(heroAmount);
            payment.setCurrency("eur");
            payment.setStripePaymentIntentId(intent.getId());
            payment.setStatus(PaymentStatus.PENDING);
            payment.setJobRequest(job);
            payment.setCustomer(customer);
            payment.setHero(hero);
            paymentRepository.save(payment);

            return PaymentIntentResponse.builder()
                    .paymentId(payment.getId())
                    .clientSecret(intent.getClientSecret())
                    .amount(amount)
                    .platformFee(platformFee)
                    .heroAmount(heroAmount)
                    .currency("eur")
                    .build();

        } catch (StripeException e) {
            log.error("Failed to create payment intent", e);
            throw new BusinessRuleException("Failed to create payment: " + e.getMessage());
        }
    }

    @Transactional
    public void handlePaymentIntentSucceeded(String paymentIntentId) {
        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for intent " + paymentIntentId));
        payment.setStatus(PaymentStatus.ESCROW_HELD);
        paymentRepository.save(payment);
    }

    @Transactional
    public void handlePaymentIntentFailed(String paymentIntentId) {
        paymentRepository.findByStripePaymentIntentId(paymentIntentId).ifPresent(payment -> {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
        });
    }

    @Transactional
    public void releaseEscrow(UUID jobId) {
        Payment payment = paymentRepository.findByJobRequestId(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for job " + jobId));

        if (payment.getStatus() != PaymentStatus.ESCROW_HELD) {
            throw new BusinessRuleException("Payment is not in ESCROW_HELD status");
        }

        HeroProfile heroProfile = heroProfileRepository.findByUserId(payment.getHero().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Hero profile not found"));

        if (heroProfile.getStripeAccountId() == null) {
            throw new BusinessRuleException("Hero does not have a Stripe account");
        }

        try {
            long heroAmountCents = payment.getHeroAmount().multiply(BigDecimal.valueOf(100)).longValue();
            String transferGroup = "job_" + jobId;
            Transfer transfer = stripeService.createTransfer(heroAmountCents, "eur",
                    heroProfile.getStripeAccountId(), transferGroup);
            payment.setStripeTransferId(transfer.getId());
            payment.setStatus(PaymentStatus.RELEASED);
            paymentRepository.save(payment);

            // Increment hero's completed jobs
            heroProfile.setCompletedJobs(heroProfile.getCompletedJobs() + 1);
            heroProfileRepository.save(heroProfile);

        } catch (StripeException e) {
            log.error("Failed to release escrow", e);
            throw new BusinessRuleException("Failed to release payment: " + e.getMessage());
        }
    }

    @Transactional
    public Payment refundPayment(UUID jobId) {
        Payment payment = paymentRepository.findByJobRequestId(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for job " + jobId));

        if (payment.getStatus() != PaymentStatus.ESCROW_HELD && payment.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessRuleException("Payment cannot be refunded in current status");
        }

        try {
            stripeService.createRefund(payment.getStripePaymentIntentId());
            payment.setStatus(PaymentStatus.REFUNDED);
            return paymentRepository.save(payment);
        } catch (StripeException e) {
            log.error("Failed to refund payment", e);
            throw new BusinessRuleException("Failed to refund payment: " + e.getMessage());
        }
    }

    @Transactional
    public Payment adminRefund(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.ESCROW_HELD) {
            throw new BusinessRuleException("Can only refund payments in ESCROW_HELD status");
        }

        try {
            stripeService.createRefund(payment.getStripePaymentIntentId());
            payment.setStatus(PaymentStatus.REFUNDED);
            return paymentRepository.save(payment);
        } catch (StripeException e) {
            log.error("Failed to refund payment", e);
            throw new BusinessRuleException("Failed to refund: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Payment getPaymentForJob(UUID jobId) {
        User current = userSyncService.getCurrentUser();
        Payment payment = paymentRepository.findByJobRequestId(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for job " + jobId));

        if (!payment.getCustomer().getId().equals(current.getId())
                && !payment.getHero().getId().equals(current.getId())) {
            throw new BusinessRuleException("You are not authorized to view this payment", HttpStatus.FORBIDDEN);
        }

        return payment;
    }

    @Transactional(readOnly = true)
    public Page<Payment> adminListPayments(PaymentStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        if (status != null) {
            return paymentRepository.findByStatus(status, pageable);
        }
        return paymentRepository.findAll(pageable);
    }
}

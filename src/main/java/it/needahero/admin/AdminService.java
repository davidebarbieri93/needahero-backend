package it.needahero.admin;

import it.needahero.common.exception.BusinessRuleException;
import it.needahero.job.JobRequest;
import it.needahero.job.JobRequestRepository;
import it.needahero.job.JobService;
import it.needahero.job.JobStatus;
import it.needahero.payment.PaymentRepository;
import it.needahero.payment.PaymentService;
import it.needahero.user.UserRepository;
import it.needahero.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobRequestRepository jobRequestRepository;
    private final PaymentRepository paymentRepository;
    private final JobService jobService;
    private final PaymentService paymentService;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        long totalHeroes = userRepository.countByRole(UserRole.HERO);
        long totalCustomers = userRepository.countByRole(UserRole.CUSTOMER);

        return AdminDashboardResponse.builder()
                .totalUsers(userRepository.count())
                .totalHeroes(totalHeroes)
                .totalCustomers(totalCustomers)
                .totalJobs(jobRequestRepository.count())
                .openJobs(jobRequestRepository.countByStatus(JobStatus.OPEN))
                .inProgressJobs(jobRequestRepository.countByStatus(JobStatus.IN_PROGRESS))
                .completedJobs(jobRequestRepository.countByStatus(JobStatus.COMPLETED))
                .totalPayments(paymentRepository.count())
                .totalRevenue(paymentRepository.sumTotalRevenue())
                .totalPlatformFees(paymentRepository.sumTotalPlatformFees())
                .build();
    }

    @Transactional
    public JobRequest adminCancelJob(UUID jobId) {
        JobRequest job = jobService.getJobById(jobId);
        if (job.getStatus() == JobStatus.COMPLETED || job.getStatus() == JobStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot cancel a job that is already completed or cancelled");
        }

        // Refund if payment exists
        try {
            paymentService.refundPayment(jobId);
        } catch (Exception ignored) {
            // No payment to refund, that's fine
        }

        job.setStatus(JobStatus.CANCELLED);
        return jobRequestRepository.save(job);
    }
}

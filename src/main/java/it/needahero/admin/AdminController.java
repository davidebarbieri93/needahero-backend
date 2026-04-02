package it.needahero.admin;

import it.needahero.common.dto.PagedResponse;
import it.needahero.job.JobRequest;
import it.needahero.job.JobRequestRepository;
import it.needahero.job.JobResponse;
import it.needahero.job.JobService;
import it.needahero.job.JobStatus;
import it.needahero.payment.Payment;
import it.needahero.payment.PaymentResponse;
import it.needahero.payment.PaymentService;
import it.needahero.payment.PaymentStatus;
import it.needahero.user.User;
import it.needahero.user.UserRepository;
import it.needahero.user.UserResponse;
import it.needahero.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserRepository userRepository;
    private final JobRequestRepository jobRequestRepository;
    private final JobService jobService;
    private final PaymentService paymentService;

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @GetMapping("/users")
    public ResponseEntity<PagedResponse<UserResponse>> listUsers(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users = userRepository.findAllWithFilters(role, search, pageable);
        return ResponseEntity.ok(PagedResponse.from(users, UserResponse::from));
    }

    @GetMapping("/jobs")
    public ResponseEntity<PagedResponse<JobResponse>> listJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<JobRequest> jobs;
        if (status != null || search != null) {
            jobs = jobRequestRepository.findAll(
                    it.needahero.job.JobSpecification.withFilters(null, null, null, null, null, null, null, status, search),
                    pageable);
        } else {
            jobs = jobRequestRepository.findAll(pageable);
        }
        return ResponseEntity.ok(PagedResponse.from(jobs,
                job -> JobResponse.from(job, (int) jobService.getProposalCount(job.getId()))));
    }

    @PostMapping("/jobs/{jobId}/cancel")
    public ResponseEntity<JobResponse> adminCancelJob(@PathVariable UUID jobId) {
        JobRequest job = adminService.adminCancelJob(jobId);
        return ResponseEntity.ok(JobResponse.from(job, (int) jobService.getProposalCount(jobId)));
    }

    @GetMapping("/payments")
    public ResponseEntity<PagedResponse<PaymentResponse>> listPayments(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Payment> payments = paymentService.adminListPayments(status, page, size);
        return ResponseEntity.ok(PagedResponse.from(payments, PaymentResponse::from));
    }

    @PostMapping("/payments/{paymentId}/refund")
    public ResponseEntity<PaymentResponse> adminRefund(@PathVariable UUID paymentId) {
        Payment payment = paymentService.adminRefund(paymentId);
        return ResponseEntity.ok(PaymentResponse.from(payment));
    }
}

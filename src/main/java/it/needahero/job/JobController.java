package it.needahero.job;

import it.needahero.common.dto.PagedResponse;
import it.needahero.payment.PaymentRepository;
import it.needahero.payment.PaymentResponse;
import it.needahero.proposal.ProposalRepository;
import it.needahero.proposal.ProposalResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final ProposalRepository proposalRepository;
    private final PaymentRepository paymentRepository;

    @PostMapping("/jobs")
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody CreateJobRequest request) {
        JobRequest job = jobService.createJob(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JobResponse.from(job, 0));
    }

    @GetMapping("/jobs")
    public ResponseEntity<PagedResponse<JobResponse>> searchJobs(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) List<UUID> skillIds,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Boolean remote,
            @RequestParam(required = false) BigDecimal budgetMin,
            @RequestParam(required = false) BigDecimal budgetMax,
            @RequestParam(required = false) JobStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<JobRequest> jobs = jobService.searchJobs(categoryId, skillIds, city, province,
                remote, budgetMin, budgetMax, status, search, sort, direction, page, size);
        PagedResponse<JobResponse> response = PagedResponse.from(jobs,
                job -> JobResponse.from(job, jobService.getProposalCount(job.getId())));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<JobDetailResponse> getJob(@PathVariable UUID jobId) {
        JobRequest job = jobService.getJobById(jobId);
        int proposalCount = jobService.getProposalCount(jobId);

        Object acceptedProposal = null;
        if (job.getAcceptedProposalId() != null) {
            acceptedProposal = proposalRepository.findById(job.getAcceptedProposalId())
                    .map(ProposalResponse::from)
                    .orElse(null);
        }

        Object payment = paymentRepository.findByJobRequestId(jobId)
                .map(PaymentResponse::from)
                .orElse(null);

        return ResponseEntity.ok(JobDetailResponse.from(job, proposalCount, acceptedProposal, payment));
    }

    @PutMapping("/jobs/{jobId}")
    public ResponseEntity<JobResponse> updateJob(@PathVariable UUID jobId,
                                                  @Valid @RequestBody UpdateJobRequest request) {
        JobRequest job = jobService.updateJob(jobId, request);
        return ResponseEntity.ok(JobResponse.from(job, jobService.getProposalCount(jobId)));
    }

    @PostMapping("/jobs/{jobId}/publish")
    public ResponseEntity<JobResponse> publishJob(@PathVariable UUID jobId) {
        JobRequest job = jobService.publishJob(jobId);
        return ResponseEntity.ok(JobResponse.from(job, jobService.getProposalCount(jobId)));
    }

    @PostMapping("/jobs/{jobId}/cancel")
    public ResponseEntity<JobResponse> cancelJob(@PathVariable UUID jobId) {
        JobRequest job = jobService.cancelJob(jobId);
        return ResponseEntity.ok(JobResponse.from(job, jobService.getProposalCount(jobId)));
    }

    @PostMapping("/jobs/{jobId}/complete")
    public ResponseEntity<JobResponse> completeJob(@PathVariable UUID jobId) {
        JobRequest job = jobService.completeJob(jobId);
        return ResponseEntity.ok(JobResponse.from(job, jobService.getProposalCount(jobId)));
    }

    @GetMapping("/jobs/my")
    public ResponseEntity<PagedResponse<JobResponse>> getMyJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<JobRequest> jobs = jobService.getMyJobs(status, page, size);
        PagedResponse<JobResponse> response = PagedResponse.from(jobs,
                job -> JobResponse.from(job, jobService.getProposalCount(job.getId())));
        return ResponseEntity.ok(response);
    }
}

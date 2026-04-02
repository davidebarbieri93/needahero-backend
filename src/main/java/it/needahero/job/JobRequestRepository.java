package it.needahero.job;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface JobRequestRepository extends JpaRepository<JobRequest, UUID>, JpaSpecificationExecutor<JobRequest> {

    Page<JobRequest> findByCustomerIdAndStatus(UUID customerId, JobStatus status, Pageable pageable);

    Page<JobRequest> findByCustomerId(UUID customerId, Pageable pageable);

    @Query("SELECT COUNT(p) FROM it.needahero.proposal.Proposal p WHERE p.jobRequest.id = :jobId")
    long countProposalsByJobId(UUID jobId);

    long countByStatus(JobStatus status);

    long count();
}

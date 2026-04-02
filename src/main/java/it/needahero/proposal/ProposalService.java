package it.needahero.proposal;

import it.needahero.common.exception.BusinessRuleException;
import it.needahero.common.exception.ResourceNotFoundException;
import it.needahero.job.JobRequest;
import it.needahero.job.JobService;
import it.needahero.job.JobStatus;
import it.needahero.user.User;
import it.needahero.user.UserSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProposalService {

    private final ProposalRepository proposalRepository;
    private final JobService jobService;
    private final UserSyncService userSyncService;

    @Transactional
    public Proposal submitProposal(UUID jobId, CreateProposalRequest request) {
        User hero = userSyncService.getCurrentUser();
        JobRequest job = jobService.getJobById(jobId);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BusinessRuleException("Can only submit proposals for OPEN jobs");
        }
        if (proposalRepository.existsByJobRequestIdAndHeroId(jobId, hero.getId())) {
            throw new BusinessRuleException("You have already submitted a proposal for this job", HttpStatus.CONFLICT);
        }

        Proposal proposal = new Proposal();
        proposal.setCoverLetter(request.getCoverLetter());
        proposal.setProposedPrice(request.getProposedPrice());
        proposal.setEstimatedDays(request.getEstimatedDays());
        proposal.setStatus(ProposalStatus.PENDING);
        proposal.setJobRequest(job);
        proposal.setHero(hero);

        return proposalRepository.save(proposal);
    }

    @Transactional
    public Proposal acceptProposal(UUID proposalId) {
        Proposal proposal = getProposalById(proposalId);
        User current = userSyncService.getCurrentUser();
        JobRequest job = proposal.getJobRequest();

        // Only job owner can accept
        if (!job.getCustomer().getId().equals(current.getId())) {
            throw new BusinessRuleException("Only the job owner can accept proposals", HttpStatus.FORBIDDEN);
        }
        if (proposal.getStatus() != ProposalStatus.PENDING) {
            throw new BusinessRuleException("Can only accept PENDING proposals");
        }
        if (job.getStatus() != JobStatus.OPEN) {
            throw new BusinessRuleException("Can only accept proposals for OPEN jobs");
        }

        // Accept this proposal
        proposal.setStatus(ProposalStatus.ACCEPTED);
        proposalRepository.save(proposal);

        // Reject all other proposals for this job
        List<Proposal> others = proposalRepository.findByJobRequestIdAndStatusNot(job.getId(), ProposalStatus.ACCEPTED);
        for (Proposal other : others) {
            if (!other.getId().equals(proposal.getId())) {
                other.setStatus(ProposalStatus.REJECTED);
                proposalRepository.save(other);
            }
        }

        // Transition job to IN_PROGRESS
        job.setStatus(JobStatus.IN_PROGRESS);
        job.setAcceptedProposalId(proposal.getId());

        return proposal;
    }

    @Transactional
    public Proposal rejectProposal(UUID proposalId) {
        Proposal proposal = getProposalById(proposalId);
        User current = userSyncService.getCurrentUser();
        JobRequest job = proposal.getJobRequest();

        if (!job.getCustomer().getId().equals(current.getId())) {
            throw new BusinessRuleException("Only the job owner can reject proposals", HttpStatus.FORBIDDEN);
        }
        if (proposal.getStatus() != ProposalStatus.PENDING) {
            throw new BusinessRuleException("Can only reject PENDING proposals");
        }

        proposal.setStatus(ProposalStatus.REJECTED);
        return proposalRepository.save(proposal);
    }

    @Transactional
    public void withdrawProposal(UUID proposalId) {
        Proposal proposal = getProposalById(proposalId);
        User current = userSyncService.getCurrentUser();

        if (!proposal.getHero().getId().equals(current.getId())) {
            throw new BusinessRuleException("You can only withdraw your own proposals", HttpStatus.FORBIDDEN);
        }
        if (proposal.getStatus() != ProposalStatus.PENDING) {
            throw new BusinessRuleException("Can only withdraw PENDING proposals");
        }

        proposal.setStatus(ProposalStatus.WITHDRAWN);
        proposalRepository.save(proposal);
    }

    @Transactional(readOnly = true)
    public Page<Proposal> getProposalsForJob(UUID jobId, int page, int size) {
        User current = userSyncService.getCurrentUser();
        JobRequest job = jobService.getJobById(jobId);

        if (!job.getCustomer().getId().equals(current.getId())) {
            throw new BusinessRuleException("Only the job owner can view proposals", HttpStatus.FORBIDDEN);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return proposalRepository.findByJobRequestId(jobId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Proposal> getMyProposals(ProposalStatus status, int page, int size) {
        User current = userSyncService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        if (status != null) {
            return proposalRepository.findByHeroIdAndStatus(current.getId(), status, pageable);
        }
        return proposalRepository.findByHeroId(current.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Proposal getProposalById(UUID proposalId) {
        return proposalRepository.findById(proposalId)
                .orElseThrow(() -> new ResourceNotFoundException("Proposal not found with id " + proposalId));
    }
}

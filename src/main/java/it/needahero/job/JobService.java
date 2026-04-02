package it.needahero.job;

import it.needahero.category.Category;
import it.needahero.category.CategoryRepository;
import it.needahero.category.Skill;
import it.needahero.category.SkillRepository;
import it.needahero.common.exception.BusinessRuleException;
import it.needahero.common.exception.ResourceNotFoundException;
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

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRequestRepository jobRequestRepository;
    private final CategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final UserSyncService userSyncService;

    @Transactional
    public JobRequest createJob(CreateJobRequest request) {
        User customer = userSyncService.getCurrentUser();
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        JobRequest job = new JobRequest();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setCity(request.getCity());
        job.setProvince(request.getProvince());
        job.setRemote(request.isRemote());
        job.setBudgetMin(request.getBudgetMin());
        job.setBudgetMax(request.getBudgetMax());
        job.setStatus(JobStatus.DRAFT);
        job.setCustomer(customer);
        job.setCategory(category);

        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            List<Skill> skills = skillRepository.findByIdIn(request.getSkillIds());
            job.setSkills(new HashSet<>(skills));
        }

        return jobRequestRepository.save(job);
    }

    @Transactional
    public JobRequest updateJob(UUID jobId, UpdateJobRequest request) {
        JobRequest job = getJobById(jobId);
        User current = userSyncService.getCurrentUser();
        checkOwnership(job, current);
        if (job.getStatus() != JobStatus.DRAFT && job.getStatus() != JobStatus.OPEN) {
            throw new BusinessRuleException("Can only update jobs in DRAFT or OPEN status");
        }

        if (request.getTitle() != null) job.setTitle(request.getTitle());
        if (request.getDescription() != null) job.setDescription(request.getDescription());
        if (request.getCity() != null) job.setCity(request.getCity());
        if (request.getProvince() != null) job.setProvince(request.getProvince());
        if (request.getRemote() != null) job.setRemote(request.getRemote());
        if (request.getBudgetMin() != null) job.setBudgetMin(request.getBudgetMin());
        if (request.getBudgetMax() != null) job.setBudgetMax(request.getBudgetMax());
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            job.setCategory(category);
        }
        if (request.getSkillIds() != null) {
            List<Skill> skills = skillRepository.findByIdIn(request.getSkillIds());
            job.setSkills(new HashSet<>(skills));
        }

        return jobRequestRepository.save(job);
    }

    @Transactional
    public JobRequest publishJob(UUID jobId) {
        JobRequest job = getJobById(jobId);
        User current = userSyncService.getCurrentUser();
        checkOwnership(job, current);
        if (job.getStatus() != JobStatus.DRAFT) {
            throw new BusinessRuleException("Can only publish jobs in DRAFT status");
        }
        job.setStatus(JobStatus.OPEN);
        return jobRequestRepository.save(job);
    }

    @Transactional
    public JobRequest cancelJob(UUID jobId) {
        JobRequest job = getJobById(jobId);
        User current = userSyncService.getCurrentUser();
        checkOwnership(job, current);
        if (job.getStatus() == JobStatus.COMPLETED || job.getStatus() == JobStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot cancel a job that is already completed or cancelled");
        }
        job.setStatus(JobStatus.CANCELLED);
        return jobRequestRepository.save(job);
    }

    @Transactional
    public JobRequest completeJob(UUID jobId) {
        JobRequest job = getJobById(jobId);
        User current = userSyncService.getCurrentUser();
        checkOwnership(job, current);
        if (job.getStatus() != JobStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Can only complete jobs that are IN_PROGRESS");
        }
        job.setStatus(JobStatus.COMPLETED);
        return jobRequestRepository.save(job);
    }

    @Transactional(readOnly = true)
    public JobRequest getJobById(UUID jobId) {
        return jobRequestRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
    }

    @Transactional(readOnly = true)
    public Page<JobRequest> searchJobs(UUID categoryId, List<UUID> skillIds, String city, String province,
                                       Boolean remote, BigDecimal budgetMin, BigDecimal budgetMax,
                                       JobStatus status, String search, String sort, String direction,
                                       int page, int size) {
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = sort != null ? sort : "createdAt";
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortField));
        return jobRequestRepository.findAll(
                JobSpecification.withFilters(categoryId, skillIds, city, province, remote, budgetMin, budgetMax, status, search),
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<JobRequest> getMyJobs(JobStatus status, int page, int size) {
        User current = userSyncService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        if (status != null) {
            return jobRequestRepository.findByCustomerIdAndStatus(current.getId(), status, pageable);
        }
        return jobRequestRepository.findByCustomerId(current.getId(), pageable);
    }

    public int getProposalCount(UUID jobId) {
        return (int) jobRequestRepository.countProposalsByJobId(jobId);
    }

    private void checkOwnership(JobRequest job, User user) {
        if (!job.getCustomer().getId().equals(user.getId())) {
            throw new BusinessRuleException("You are not the owner of this job", HttpStatus.FORBIDDEN);
        }
    }
}

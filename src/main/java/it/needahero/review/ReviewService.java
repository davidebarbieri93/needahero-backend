package it.needahero.review;

import it.needahero.common.exception.BusinessRuleException;
import it.needahero.common.exception.ResourceNotFoundException;
import it.needahero.hero.HeroProfileRepository;
import it.needahero.job.JobRequest;
import it.needahero.job.JobService;
import it.needahero.job.JobStatus;
import it.needahero.proposal.Proposal;
import it.needahero.proposal.ProposalRepository;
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

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final JobService jobService;
    private final ProposalRepository proposalRepository;
    private final HeroProfileRepository heroProfileRepository;
    private final UserSyncService userSyncService;

    @Transactional
    public Review createReview(UUID jobId, CreateReviewRequest request) {
        User reviewer = userSyncService.getCurrentUser();
        JobRequest job = jobService.getJobById(jobId);

        // Only the customer can review
        if (!job.getCustomer().getId().equals(reviewer.getId())) {
            throw new BusinessRuleException("Only the job owner can leave a review", HttpStatus.FORBIDDEN);
        }
        // Only completed jobs can be reviewed
        if (job.getStatus() != JobStatus.COMPLETED) {
            throw new BusinessRuleException("Can only review completed jobs");
        }
        // One review per job
        if (reviewRepository.existsByJobRequestIdAndReviewerId(jobId, reviewer.getId())) {
            throw new BusinessRuleException("You have already reviewed this job", HttpStatus.CONFLICT);
        }

        // Find the hero from the accepted proposal
        if (job.getAcceptedProposalId() == null) {
            throw new BusinessRuleException("No accepted proposal for this job");
        }
        Proposal acceptedProposal = proposalRepository.findById(job.getAcceptedProposalId())
                .orElseThrow(() -> new ResourceNotFoundException("Accepted proposal not found"));
        User hero = acceptedProposal.getHero();

        Review review = new Review();
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setJobRequest(job);
        review.setReviewer(reviewer);
        review.setHero(hero);
        review = reviewRepository.save(review);

        // Recalculate hero's average rating
        recalculateHeroRating(hero.getId());

        return review;
    }

    @Transactional(readOnly = true)
    public Page<Review> getHeroReviews(UUID heroId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return reviewRepository.findByHeroId(heroId, pageable);
    }

    private void recalculateHeroRating(UUID heroUserId) {
        heroProfileRepository.findByUserId(heroUserId).ifPresent(profile -> {
            Double avgRating = reviewRepository.averageRatingByHeroId(heroUserId);
            long totalReviews = reviewRepository.countByHeroId(heroUserId);
            profile.setAverageRating(avgRating != null ? avgRating : 0);
            profile.setTotalReviews((int) totalReviews);
            heroProfileRepository.save(profile);
        });
    }
}

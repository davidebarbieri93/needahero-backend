package it.needahero.review;

import it.needahero.common.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/jobs/{jobId}/reviews")
    public ResponseEntity<ReviewResponse> createReview(@PathVariable UUID jobId,
                                                        @Valid @RequestBody CreateReviewRequest request) {
        Review review = reviewService.createReview(jobId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponse.from(review));
    }

    @GetMapping("/heroes/{heroId}/reviews")
    public ResponseEntity<PagedResponse<ReviewResponse>> listHeroReviews(
            @PathVariable UUID heroId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Review> reviews = reviewService.getHeroReviews(heroId, page, size);
        return ResponseEntity.ok(PagedResponse.from(reviews, ReviewResponse::from));
    }
}

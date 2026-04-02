package it.needahero.job;

import it.needahero.category.CategoryResponse;
import it.needahero.category.SkillResponse;
import it.needahero.user.UserSummary;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class JobDetailResponse {
    private UUID id;
    private String title;
    private String description;
    private JobStatus status;
    private UserSummary customer;
    private CategoryResponse category;
    private List<SkillResponse> skills;
    private String city;
    private String province;
    private boolean remote;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private int proposalCount;
    private Instant createdAt;
    private Instant updatedAt;
    private Object acceptedProposal;
    private Object payment;

    public static JobDetailResponse from(JobRequest job, int proposalCount, Object acceptedProposal, Object payment) {
        return JobDetailResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .status(job.getStatus())
                .customer(UserSummary.from(job.getCustomer()))
                .category(CategoryResponse.from(job.getCategory()))
                .skills(job.getSkills().stream().map(SkillResponse::from).toList())
                .city(job.getCity())
                .province(job.getProvince())
                .remote(job.isRemote())
                .budgetMin(job.getBudgetMin())
                .budgetMax(job.getBudgetMax())
                .proposalCount(proposalCount)
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .acceptedProposal(acceptedProposal)
                .payment(payment)
                .build();
    }
}

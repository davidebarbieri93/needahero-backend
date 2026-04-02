package it.needahero.proposal;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class ProposalResponse {
    private UUID id;
    private UUID jobId;
    private String jobTitle;
    private HeroSummary hero;
    private String coverLetter;
    private BigDecimal proposedPrice;
    private Integer estimatedDays;
    private ProposalStatus status;
    private Instant createdAt;

    public static ProposalResponse from(Proposal proposal) {
        return ProposalResponse.builder()
                .id(proposal.getId())
                .jobId(proposal.getJobRequest().getId())
                .jobTitle(proposal.getJobRequest().getTitle())
                .hero(HeroSummary.from(proposal.getHero()))
                .coverLetter(proposal.getCoverLetter())
                .proposedPrice(proposal.getProposedPrice())
                .estimatedDays(proposal.getEstimatedDays())
                .status(proposal.getStatus())
                .createdAt(proposal.getCreatedAt())
                .build();
    }
}

package it.needahero.proposal;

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
public class ProposalController {

    private final ProposalService proposalService;

    @PostMapping("/jobs/{jobId}/proposals")
    public ResponseEntity<ProposalResponse> submitProposal(@PathVariable UUID jobId,
                                                            @Valid @RequestBody CreateProposalRequest request) {
        Proposal proposal = proposalService.submitProposal(jobId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProposalResponse.from(proposal));
    }

    @GetMapping("/jobs/{jobId}/proposals")
    public ResponseEntity<PagedResponse<ProposalResponse>> listProposalsForJob(
            @PathVariable UUID jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Proposal> proposals = proposalService.getProposalsForJob(jobId, page, size);
        return ResponseEntity.ok(PagedResponse.from(proposals, ProposalResponse::from));
    }

    @GetMapping("/proposals/my")
    public ResponseEntity<PagedResponse<ProposalResponse>> getMyProposals(
            @RequestParam(required = false) ProposalStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Proposal> proposals = proposalService.getMyProposals(status, page, size);
        return ResponseEntity.ok(PagedResponse.from(proposals, ProposalResponse::from));
    }

    @PostMapping("/proposals/{proposalId}/accept")
    public ResponseEntity<ProposalResponse> acceptProposal(@PathVariable UUID proposalId) {
        Proposal proposal = proposalService.acceptProposal(proposalId);
        return ResponseEntity.ok(ProposalResponse.from(proposal));
    }

    @PostMapping("/proposals/{proposalId}/reject")
    public ResponseEntity<ProposalResponse> rejectProposal(@PathVariable UUID proposalId) {
        Proposal proposal = proposalService.rejectProposal(proposalId);
        return ResponseEntity.ok(ProposalResponse.from(proposal));
    }

    @DeleteMapping("/proposals/{proposalId}")
    public ResponseEntity<Void> withdrawProposal(@PathVariable UUID proposalId) {
        proposalService.withdrawProposal(proposalId);
        return ResponseEntity.noContent().build();
    }
}

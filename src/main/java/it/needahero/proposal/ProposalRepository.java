package it.needahero.proposal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProposalRepository extends JpaRepository<Proposal, UUID> {
    Page<Proposal> findByJobRequestId(UUID jobRequestId, Pageable pageable);
    Page<Proposal> findByHeroId(UUID heroId, Pageable pageable);
    Page<Proposal> findByHeroIdAndStatus(UUID heroId, ProposalStatus status, Pageable pageable);
    Optional<Proposal> findByJobRequestIdAndHeroId(UUID jobRequestId, UUID heroId);
    boolean existsByJobRequestIdAndHeroId(UUID jobRequestId, UUID heroId);
    List<Proposal> findByJobRequestIdAndStatusNot(UUID jobRequestId, ProposalStatus status);
    long countByJobRequestId(UUID jobRequestId);
}

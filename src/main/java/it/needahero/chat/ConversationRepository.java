package it.needahero.chat;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    @Query("SELECT c FROM Conversation c WHERE (c.customer.id = :userId OR c.hero.id = :userId)")
    Page<Conversation> findByParticipant(UUID userId, Pageable pageable);

    Optional<Conversation> findByJobRequestIdAndCustomerIdAndHeroId(UUID jobRequestId, UUID customerId, UUID heroId);
}

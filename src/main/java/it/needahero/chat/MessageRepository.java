package it.needahero.chat;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    Page<Message> findByConversationIdOrderByCreatedAtAsc(UUID conversationId, Pageable pageable);

    @Query("SELECT m FROM Message m WHERE m.conversation.id = :conversationId ORDER BY m.createdAt DESC LIMIT 1")
    Optional<Message> findLastByConversationId(UUID conversationId);

    @Query("SELECT COUNT(m) FROM Message m WHERE m.conversation.id = :conversationId " +
           "AND m.sender.id != :userId AND m.readByRecipient = false")
    long countUnreadMessages(UUID conversationId, UUID userId);

    @Modifying
    @Query("UPDATE Message m SET m.readByRecipient = true WHERE m.conversation.id = :conversationId " +
           "AND m.sender.id != :userId AND m.readByRecipient = false")
    void markAsRead(UUID conversationId, UUID userId);
}

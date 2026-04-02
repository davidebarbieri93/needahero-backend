package it.needahero.chat;

import it.needahero.user.UserSummary;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class ConversationResponse {
    private UUID id;
    private UUID jobId;
    private String jobTitle;
    private UserSummary otherParticipant;
    private MessageResponse lastMessage;
    private long unreadCount;
    private Instant createdAt;
}

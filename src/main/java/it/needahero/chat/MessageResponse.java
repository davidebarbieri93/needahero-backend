package it.needahero.chat;

import it.needahero.user.UserSummary;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class MessageResponse {
    private UUID id;
    private UUID conversationId;
    private UserSummary sender;
    private String content;
    private boolean readByRecipient;
    private Instant createdAt;

    public static MessageResponse from(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversation().getId())
                .sender(UserSummary.from(message.getSender()))
                .content(message.getContent())
                .readByRecipient(message.isReadByRecipient())
                .createdAt(message.getCreatedAt())
                .build();
    }
}

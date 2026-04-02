package it.needahero.chat;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class StartConversationRequest {
    @NotNull
    private UUID otherUserId;
}

package it.needahero.chat;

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
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/conversations")
    public ResponseEntity<PagedResponse<ConversationResponse>> listConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ConversationResponse> conversations = chatService.listConversations(page, size);
        return ResponseEntity.ok(PagedResponse.from(conversations));
    }

    @PostMapping("/jobs/{jobId}/conversations")
    public ResponseEntity<ConversationResponse> startConversation(
            @PathVariable UUID jobId,
            @Valid @RequestBody StartConversationRequest request) {
        ConversationResponse response = chatService.startConversation(jobId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<PagedResponse<MessageResponse>> getMessages(
            @PathVariable UUID conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<MessageResponse> messages = chatService.getMessages(conversationId, page, size);
        return ResponseEntity.ok(PagedResponse.from(messages));
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable UUID conversationId,
            @Valid @RequestBody SendMessageRequest request) {
        MessageResponse message = chatService.sendMessage(conversationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }
}

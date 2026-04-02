package it.needahero.chat;

import it.needahero.common.exception.BusinessRuleException;
import it.needahero.common.exception.ResourceNotFoundException;
import it.needahero.job.JobRequest;
import it.needahero.job.JobService;
import it.needahero.user.User;
import it.needahero.user.UserRepository;
import it.needahero.user.UserSummary;
import it.needahero.user.UserSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final JobService jobService;
    private final UserRepository userRepository;
    private final UserSyncService userSyncService;

    @Transactional
    public ConversationResponse startConversation(UUID jobId, StartConversationRequest request) {
        User currentUser = userSyncService.getCurrentUser();
        JobRequest job = jobService.getJobById(jobId);
        User otherUser = userRepository.findById(request.getOtherUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Determine customer and hero
        UUID customerId;
        UUID heroId;
        if (job.getCustomer().getId().equals(currentUser.getId())) {
            customerId = currentUser.getId();
            heroId = otherUser.getId();
        } else {
            customerId = otherUser.getId();
            heroId = currentUser.getId();
        }

        // Find existing or create new
        return conversationRepository.findByJobRequestIdAndCustomerIdAndHeroId(jobId, customerId, heroId)
                .map(conv -> buildConversationResponse(conv, currentUser))
                .orElseGet(() -> {
                    Conversation conv = new Conversation();
                    conv.setJobRequest(job);
                    conv.setCustomer(job.getCustomer().getId().equals(customerId) ? job.getCustomer() : otherUser);
                    conv.setHero(job.getCustomer().getId().equals(heroId) ? job.getCustomer() : otherUser);
                    // Resolve correctly
                    if (customerId.equals(currentUser.getId())) {
                        conv.setCustomer(currentUser);
                        conv.setHero(otherUser);
                    } else {
                        conv.setCustomer(otherUser);
                        conv.setHero(currentUser);
                    }
                    conv = conversationRepository.save(conv);
                    return buildConversationResponse(conv, currentUser);
                });
    }

    @Transactional(readOnly = true)
    public Page<ConversationResponse> listConversations(int page, int size) {
        User currentUser = userSyncService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Conversation> conversations = conversationRepository.findByParticipant(currentUser.getId(), pageable);
        return conversations.map(conv -> buildConversationResponse(conv, currentUser));
    }

    @Transactional
    public Page<MessageResponse> getMessages(UUID conversationId, int page, int size) {
        User currentUser = userSyncService.getCurrentUser();
        Conversation conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        checkParticipant(conv, currentUser);

        // Mark messages as read
        messageRepository.markAsRead(conversationId, currentUser.getId());

        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId, pageable)
                .map(MessageResponse::from);
    }

    @Transactional
    public MessageResponse sendMessage(UUID conversationId, SendMessageRequest request) {
        User currentUser = userSyncService.getCurrentUser();
        Conversation conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        checkParticipant(conv, currentUser);

        Message message = new Message();
        message.setContent(request.getContent());
        message.setConversation(conv);
        message.setSender(currentUser);
        message.setReadBySender(true);
        message.setReadByRecipient(false);
        message = messageRepository.save(message);

        return MessageResponse.from(message);
    }

    private ConversationResponse buildConversationResponse(Conversation conv, User currentUser) {
        User otherParticipant = conv.getCustomer().getId().equals(currentUser.getId())
                ? conv.getHero() : conv.getCustomer();

        MessageResponse lastMessage = messageRepository.findLastByConversationId(conv.getId())
                .map(MessageResponse::from)
                .orElse(null);

        long unreadCount = messageRepository.countUnreadMessages(conv.getId(), currentUser.getId());

        return ConversationResponse.builder()
                .id(conv.getId())
                .jobId(conv.getJobRequest().getId())
                .jobTitle(conv.getJobRequest().getTitle())
                .otherParticipant(UserSummary.from(otherParticipant))
                .lastMessage(lastMessage)
                .unreadCount(unreadCount)
                .createdAt(conv.getCreatedAt())
                .build();
    }

    private void checkParticipant(Conversation conv, User user) {
        if (!conv.getCustomer().getId().equals(user.getId())
                && !conv.getHero().getId().equals(user.getId())) {
            throw new BusinessRuleException("You are not a participant in this conversation", HttpStatus.FORBIDDEN);
        }
    }
}

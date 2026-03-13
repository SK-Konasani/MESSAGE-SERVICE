package com.revconnect.messageservice.service;

import com.revconnect.messageservice.client.NotificationClient;
import com.revconnect.messageservice.client.UserClient;
import com.revconnect.messageservice.dto.MessageResponseDTO;
import com.revconnect.messageservice.dto.SharedPostPayloadDTO;
import com.revconnect.messageservice.dto.UserDTO;
import com.revconnect.messageservice.model.Message;
import com.revconnect.messageservice.repository.MessageRepository;
import com.revconnect.messageservice.util.AuthUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserClient userClient;
    private final NotificationClient notificationClient;

    public MessageService(MessageRepository messageRepository,
                          UserClient userClient,
                          NotificationClient notificationClient) {
        this.messageRepository = messageRepository;
        this.userClient = userClient;
        this.notificationClient = notificationClient;
    }

    public MessageResponseDTO sendMessage(Long receiverId, String content, SharedPostPayloadDTO sharedPost) {
        Long currentUserId = AuthUtil.getLoggedInUserId();

        // Validate receiver exists (could throw feign exception if not found)
        UserDTO receiverUser = userClient.getUserById(receiverId);
        if (receiverUser == null) {
            throw new RuntimeException("Receiver not found");
        }

        Message message = new Message(currentUserId, receiverId, content);
        if (sharedPost != null) {
            message.setSharedPostId(sharedPost.getPostId());
            message.setSharedPostMediaUrl(sharedPost.getMediaUrl());
            message.setSharedPostMediaType(sharedPost.getMediaType());
            message.setSharedPostDescription(sharedPost.getDescription());
            message.setSharedPostAuthorUsername(sharedPost.getAuthorUsername());
        }
        Message saved = messageRepository.save(message);

        // Send Notification asynchronously or synchronously
        try {
            notificationClient.sendNotification(receiverId, currentUserId, "MESSAGE", saved.getId());
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
        }

        return mapToDTO(saved);
    }

    @Transactional
    public List<MessageResponseDTO> getConversation(Long otherUserId) {
        Long currentUserId = AuthUtil.getLoggedInUserId();

        messageRepository.markConversationAsRead(currentUserId, otherUserId);

        return messageRepository.findConversation(currentUserId, otherUserId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getMessagePartners() {
        Long currentUserId = AuthUtil.getLoggedInUserId();
        List<Long> partnerIds = messageRepository.findMessagePartnerIds(currentUserId);
        
        return partnerIds.stream()
                .map(id -> {
                    try {
                        return userClient.getUserById(id);
                    } catch (Exception e) {
                        return new UserDTO(id, "Unknown User", "");
                    }
                })
                .collect(Collectors.toList());
    }

    public long getUnreadCount() {
        Long currentUserId = AuthUtil.getLoggedInUserId();
        return messageRepository.countByReceiverIdAndReadFalse(currentUserId);
    }

    public Map<Long, Long> getUnreadCountByPartner() {
        Long currentUserId = AuthUtil.getLoggedInUserId();
        List<Object[]> rows = messageRepository.countUnreadBySender(currentUserId);
        Map<Long, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            if (row == null || row.length < 2) continue;
            Long partnerId = row[0] instanceof Number ? ((Number) row[0]).longValue() : null;
            Long unreadCount = row[1] instanceof Number ? ((Number) row[1]).longValue() : 0L;
            if (partnerId != null) {
                result.put(partnerId, unreadCount);
            }
        }
        return result;
    }

    public MessageResponseDTO editMessage(Long messageId, String newContent) {
        Long currentUserId = AuthUtil.getLoggedInUserId();
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getSenderId().equals(currentUserId)) {
            throw new RuntimeException("Unauthorized: You can only edit your own messages");
        }

        message.setContent(newContent);
        Message updated = messageRepository.save(message);
        return mapToDTO(updated);
    }

    public void deleteMessage(Long messageId) {
        Long currentUserId = AuthUtil.getLoggedInUserId();
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getSenderId().equals(currentUserId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own messages");
        }

        messageRepository.delete(message);
    }

    private MessageResponseDTO mapToDTO(Message message) {
        UserDTO sender = null;
        UserDTO receiver = null;

        try {
            sender = userClient.getUserById(message.getSenderId());
        } catch (Exception ignored) {}
        
        try {
            receiver = userClient.getUserById(message.getReceiverId());
        } catch (Exception ignored) {}

        return new MessageResponseDTO(
                message.getId(),
                message.getSenderId(),
                sender != null ? sender.getUsername() : "Unknown",
                message.getReceiverId(),
                receiver != null ? receiver.getUsername() : "Unknown",
                message.getContent(),
                message.getSharedPostId(),
                message.getSharedPostMediaUrl(),
                message.getSharedPostMediaType(),
                message.getSharedPostDescription(),
                message.getSharedPostAuthorUsername(),
                message.getTimestamp()
        );
    }
}

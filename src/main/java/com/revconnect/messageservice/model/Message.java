package com.revconnect.messageservice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sender_id", nullable = false)
    private Long senderId;

    @Column(name = "receiver_id", nullable = false)
    private Long receiverId;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(name = "shared_post_id")
    private Long sharedPostId;

    @Lob
    @Column(name = "shared_post_media_url", columnDefinition = "LONGTEXT")
    private String sharedPostMediaUrl;

    @Column(name = "shared_post_media_type", length = 40)
    private String sharedPostMediaType;

    @Column(name = "shared_post_description", length = 2000)
    private String sharedPostDescription;

    @Column(name = "shared_post_author_username", length = 120)
    private String sharedPostAuthorUsername;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime timestamp;

    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    public Message() {}

    public Message(Long senderId, Long receiverId, String content) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Long getSharedPostId() { return sharedPostId; }
    public void setSharedPostId(Long sharedPostId) { this.sharedPostId = sharedPostId; }

    public String getSharedPostMediaUrl() { return sharedPostMediaUrl; }
    public void setSharedPostMediaUrl(String sharedPostMediaUrl) { this.sharedPostMediaUrl = sharedPostMediaUrl; }

    public String getSharedPostMediaType() { return sharedPostMediaType; }
    public void setSharedPostMediaType(String sharedPostMediaType) { this.sharedPostMediaType = sharedPostMediaType; }

    public String getSharedPostDescription() { return sharedPostDescription; }
    public void setSharedPostDescription(String sharedPostDescription) { this.sharedPostDescription = sharedPostDescription; }

    public String getSharedPostAuthorUsername() { return sharedPostAuthorUsername; }
    public void setSharedPostAuthorUsername(String sharedPostAuthorUsername) { this.sharedPostAuthorUsername = sharedPostAuthorUsername; }

    @JsonProperty("isRead")
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}

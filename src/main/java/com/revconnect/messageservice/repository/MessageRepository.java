package com.revconnect.messageservice.repository;

import com.revconnect.messageservice.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE (m.senderId = :user1 AND m.receiverId = :user2) OR (m.senderId = :user2 AND m.receiverId = :user1) ORDER BY m.timestamp ASC")
    List<Message> findConversation(@Param("user1") Long user1, @Param("user2") Long user2);

    @Query("SELECT DISTINCT CASE WHEN m.senderId = :userId THEN m.receiverId ELSE m.senderId END FROM Message m WHERE m.senderId = :userId OR m.receiverId = :userId")
    List<Long> findMessagePartnerIds(@Param("userId") Long userId);

    long countByReceiverIdAndReadFalse(Long receiverId);

    @Query("SELECT m.senderId, COUNT(m) FROM Message m WHERE m.receiverId = :receiverId AND m.read = false GROUP BY m.senderId")
    List<Object[]> countUnreadBySender(@Param("receiverId") Long receiverId);

    @Modifying
    @Query("UPDATE Message m SET m.read = true WHERE m.receiverId = :receiverId AND m.senderId = :senderId AND m.read = false")
    int markConversationAsRead(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);
}

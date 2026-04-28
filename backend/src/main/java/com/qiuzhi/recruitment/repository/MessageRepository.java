package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.Message;
import com.qiuzhi.recruitment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findBySenderOrderByCreatedAtAsc(User sender);
    List<Message> findByReceiverOrderByCreatedAtAsc(User receiver);
    
    @Query("SELECT m FROM Message m WHERE " +
           "(m.sender = :user1 AND m.receiver = :user2) OR " +
           "(m.sender = :user2 AND m.receiver = :user1) " +
           "ORDER BY m.createdAt ASC")
    List<Message> findConversation(@Param("user1") User user1, @Param("user2") User user2);
    
    long countByReceiverAndIsRead(User receiver, boolean isRead);
}

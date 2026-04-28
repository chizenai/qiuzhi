package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Message;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MessageService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Transactional
    public Message sendMessage(User sender, User receiver, String content, Integer type) {
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setType(type != null ? type : Message.TYPE_TEXT);
        message.setIsRead(false);
        
        return messageRepository.save(message);
    }
    
    public List<Message> getConversation(User user1, User user2) {
        return messageRepository.findConversation(user1, user2);
    }
    
    @Transactional
    public void markAsRead(List<Message> messages) {
        messages.forEach(msg -> {
            if (!msg.getIsRead()) {
                msg.setIsRead(true);
                messageRepository.save(msg);
            }
        });
    }
    
    public long getUnreadCount(User user) {
        return messageRepository.countByReceiverAndIsRead(user, false);
    }
}

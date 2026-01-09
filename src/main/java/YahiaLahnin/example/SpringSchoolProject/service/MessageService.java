package YahiaLahnin.example.SpringSchoolProject.service;

import YahiaLahnin.example.SpringSchoolProject.dto.MessageDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.SendMessageDTO;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.Message;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.User;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MessageRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {
    
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public MessageDTO sendMessage(Long senderId, SendMessageDTO dto) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        
        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));
        
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(dto.getContent());
        message.setSentAt(LocalDateTime.now());
        
        message = messageRepository.save(message);
        return toDTO(message, senderId);
    }
    
    @Transactional
    public void sendSystemMessage(Long senderId, Long receiverId, String content) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));
        
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());
        
        messageRepository.save(message);
    }
    
    public List<MessageDTO> getAllMessagesForUser(Long userId) {
        return messageRepository.findAllMessagesForUser(userId).stream()
                .map(msg -> toDTO(msg, userId))
                .collect(Collectors.toList());
    }
    
    public List<MessageDTO> getConversation(Long userId1, Long userId2) {
        return messageRepository.findConversation(userId1, userId2).stream()
                .map(msg -> toDTO(msg, userId1))
                .collect(Collectors.toList());
    }
    
    private MessageDTO toDTO(Message message, Long currentUserId) {
        boolean isFromCurrentUser = message.getSender().getId().equals(currentUserId);
        return new MessageDTO(
                message.getId(),
                message.getSender().getId(),
                message.getSender().getUsername(),
                message.getReceiver().getId(),
                message.getReceiver().getUsername(),
                message.getContent(),
                message.getSentAt(),
                isFromCurrentUser
        );
    }
}

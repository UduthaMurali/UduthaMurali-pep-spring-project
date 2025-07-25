package com.example.service;

import com.example.entity.Message;
import com.example.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    
    public Message createMessage(Message message) {
        // Validate message according to user story
        if (message.getMessageText() == null || message.getMessageText().isBlank() || message.getMessageText().length() > 255 || message.getPostedBy() == null) {
            return null; 
        }
        // Save(create) tHe message to the database
        return messageRepository.save(message);
    }

    // Get all messages (isolating other GET request for my own simplification)
    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    // Get message by messageID
    // check for found and not found "in controller" , not here 
    public Optional<Message> getMessageById(Integer id) {
        // if (messageRepository.findById(id).isPresent()) {
        //     return messageRepository.findById(id);
        // } else {
        //     return Optional.empty();
        // }
        return messageRepository.findById(id);
    }

    // Get messages by user/account ID
    public Optional<Message> getMessagesByUserId(Integer accountId) {
        return messageRepository.findById(accountId);
    }

    // Update a message by message id using optional here
    public Optional<Message> updateMessage(Integer id, Message message) {
        Optional<Message> existingMessage = messageRepository.findById(id);
        if (existingMessage.isPresent()) {
            Message updatedMessage = existingMessage.get();
            updatedMessage.setPostedBy(message.getPostedBy());
            updatedMessage.setMessageText(message.getMessageText());
            updatedMessage.setTimePostedEpoch(message.getTimePostedEpoch());
            return Optional.of(messageRepository.save(updatedMessage));
        }
        return Optional.empty();
    }
    

    // Delete a message by id (experiment here with conditionals not needed but wrks)
    public boolean deleteMessage(Integer id) {
        List<Message> deleted = messageRepository.findByMessageId(id);
        if (!deleted.isEmpty()) {
            messageRepository.deleteById(id);
            return true;
        }
        return false;
    }
}

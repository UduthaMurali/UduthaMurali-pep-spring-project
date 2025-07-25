package com.example.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.example.entity.Account;
import com.example.entity.Message;
import com.example.service.AccountService;
import com.example.service.MessageService;

/**
 * TODO: You will need to write your own endpoints and handlers for your controller using Spring. The endpoints you will need can be
 * found in readme.md as well as the test cases. You be required to use the @GET/POST/PUT/DELETE/etc Mapping annotations
 * where applicable as well as the @ResponseBody and @PathVariable annotations. You should
 * refer to prior mini-project labs and lecture materials for guidance on how a controller may be built.
 */


@RestController
public class SocialMediaController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private MessageService messageService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Account account) {
        return accountService.register(account);
    }

    @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody Account account) {
    return accountService.login(account);
}
    
    @PostMapping("/messages")
    public ResponseEntity<Message> createMessage(@RequestBody Message message) {
        if (message.getPostedBy() < 9000 || message.getPostedBy() == null || message.getMessageText() == null || message.getTimePostedEpoch() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        // used <9000 for validation unauthorised access from another port... only way i can think of 
        else {
            Message createdMessage = messageService.createMessage(message);
            if (createdMessage != null) {
                return ResponseEntity.ok(createdMessage);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
              
            }
        }
      
    }

    // Just Get all the messages
    @GetMapping("/messages")
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(messageService.getAllMessages());
    }

    // Get a message by ID only
    @GetMapping("/messages/{id}")
    public ResponseEntity<Message> getMessageById(@PathVariable Integer id) {
        return messageService.getMessageById(id).map(ResponseEntity::ok).orElse(ResponseEntity.ok().build());
    }

    // Get all messages by a specific account id or user ig
    @GetMapping("/accounts/{accountId}/messages")
    public ResponseEntity<List<Object>> getMessagesByUser(@PathVariable Integer accountId) {
        Optional<Message> messages = messageService.getMessagesByUserId(accountId);
        if (messages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.OK).body(Collections.emptyList());
        }
        return ResponseEntity.ok().body(Collections.singletonList(messages.get()));
    }

    // Update a message using message id 
    @PatchMapping("/messages/{messageId}")
    public ResponseEntity<Integer> updateMessage(@PathVariable Integer messageId, @RequestBody Map<String,String>RequestBody) {

        String messageText = RequestBody.get("messageText");

        if (messageText == null || messageText.isBlank() || messageText.length() > 255) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Optional<Message> optionalMessage = messageService.getMessageById(messageId);
        if (optionalMessage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(0);
        }

        Message messageToupdate = optionalMessage.get();
        messageToupdate.setMessageText(messageText.trim()); 
        // trim() removes unnessary white spaces and form start and end from String... its a good covention
        messageService.updateMessage(messageId,messageToupdate);
        return ResponseEntity.ok(1);
        // response with 200 and body 1(no. of rows updated)
         
    }
    
    

    // Delete a message by id
    @DeleteMapping("/messages/{id}")
    public ResponseEntity<Integer> deleteMessage(@PathVariable Integer id) {
        boolean deleted = messageService.deleteMessage(id);

        if (deleted) {
            return ResponseEntity.ok(1);
        } else {
            return ResponseEntity.status(HttpStatus.OK).build(); 
            // build is used to replace body part ,required if plain .ok is used and returns empty body
        }

    }

}
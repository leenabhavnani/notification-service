package com.notificationservices.controller;

import com.notificationservices.model.Notification;
import com.notificationservices.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    // BAD: Same CRUD pattern as other two services (third time!)
    @PostMapping
    public ResponseEntity<Notification> createNotification(@RequestBody Notification notification) {
        try {
            // BAD: Validation in controller
            if(notification.getMessage() == null || notification.getMessage().isEmpty()) {
                throw new RuntimeException("Message is required");
            }
            
            if(notification.getRecipientEmail() == null || 
               notification.getRecipientEmail().isEmpty()) {
                throw new RuntimeException("Recipient email is required");
            }
            
            // BAD: Business logic in controller
            notification.setCreatedDate(new Date());
            notification.setStatus("PENDING");
            notification.setCreatedBy("SYSTEM");
            notification.setRead(false);
            notification.setRetryCount(0);
            
            Notification savedNotification = notificationService.save(notification);
            return new ResponseEntity<>(savedNotification, HttpStatus.CREATED);
        } catch (Exception e) {
            // BAD: Poor exception handling
            throw new RuntimeException("Error creating notification: " + e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Notification> getNotification(@PathVariable Long id) {
        Notification notification = notificationService.findById(id);
        if(notification == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(notification, HttpStatus.OK);
    }
    
    @GetMapping
    public ResponseEntity<List<Notification>> getAllNotifications() {
        // BAD: No pagination
        List<Notification> notifications = notificationService.findAll();
        return new ResponseEntity<>(notifications, HttpStatus.OK);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Notification> updateNotification(@PathVariable Long id, 
                                                            @RequestBody Notification notification) {
        // BAD: Duplicate validation
        if(notification.getMessage() == null || notification.getMessage().isEmpty()) {
            throw new RuntimeException("Message is required");
        }
        
        notification.setId(id);
        
        // BAD: Duplicate date logic
        notification.setUpdatedDate(new Date());
        notification.setUpdatedBy("SYSTEM");
        
        Notification updatedNotification = notificationService.update(notification);
        return new ResponseEntity<>(updatedNotification, HttpStatus.OK);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    @PostMapping("/{id}/send")
    public ResponseEntity<Notification> sendNotification(@PathVariable Long id) {
        Notification notification = notificationService.findById(id);
        if(notification == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // BAD: Business logic in controller (duplicate pattern)
        notification.setStatus("SENT");
        notification.setSentDate(new Date());
        notification.setUpdatedDate(new Date());
        
        Notification updatedNotification = notificationService.update(notification);
        return new ResponseEntity<>(updatedNotification, HttpStatus.OK);
    }
    
    @PostMapping("/{id}/retry")
    public ResponseEntity<Notification> retryNotification(@PathVariable Long id) {
        Notification notification = notificationService.findById(id);
        if(notification == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // BAD: Business logic in controller
        if(!notificationService.shouldRetry(notification)) {
            throw new RuntimeException("Maximum retry attempts reached");
        }
        
        notification.setRetryCount(notification.getRetryCount() + 1);
        notification.setStatus("RETRYING");
        notification.setUpdatedDate(new Date());
        
        Notification updatedNotification = notificationService.update(notification);
        return new ResponseEntity<>(updatedNotification, HttpStatus.OK);
    }
    
    @PostMapping("/{id}/markAsRead")
    public ResponseEntity<Notification> markAsRead(@PathVariable Long id) {
        Notification notification = notificationService.findById(id);
        if(notification == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // BAD: Simple update in controller
        notification.setRead(true);
        notification.setUpdatedDate(new Date());
        
        Notification updatedNotification = notificationService.update(notification);
        return new ResponseEntity<>(updatedNotification, HttpStatus.OK);
    }
    
    @PostMapping("/{id}/fail")
    public ResponseEntity<Notification> markAsFailed(@PathVariable Long id) {
        Notification notification = notificationService.findById(id);
        if(notification == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        // BAD: Duplicate status update pattern
        notification.setStatus("FAILED");
        notification.setUpdatedDate(new Date());
        
        Notification updatedNotification = notificationService.update(notification);
        return new ResponseEntity<>(updatedNotification, HttpStatus.OK);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getNotificationsByUserId(@PathVariable Long userId) {
        List<Notification> notifications = notificationService.findByUserId(userId);
        return new ResponseEntity<>(notifications, HttpStatus.OK);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Notification>> getNotificationsByStatus(@PathVariable String status) {
        List<Notification> notifications = notificationService.findByStatus(status);
        return new ResponseEntity<>(notifications, HttpStatus.OK);
    }
    
    @GetMapping("/email/{email}")
    public ResponseEntity<List<Notification>> getNotificationsByEmail(@PathVariable String email) {
        // BAD: Duplicate email validation in controller
        if(email == null || !email.contains("@")) {
            throw new RuntimeException("Invalid email format");
        }
        
        List<Notification> notifications = notificationService.findByRecipientEmail(email);
        return new ResponseEntity<>(notifications, HttpStatus.OK);
    }
}

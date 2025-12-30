package com.notificationservices.service;

import com.notificationservices.model.Notification;
import com.notificationservices.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    public Notification save(Notification notification) {
        // BAD: Duplicate validation pattern (third time!)
        if(notification.getMessage() == null || notification.getMessage().isEmpty()) {
            throw new RuntimeException("Message is required");
        }
        
        // BAD: Duplicate email validation (same logic as UserService)
        if(notification.getRecipientEmail() != null && 
           !notification.getRecipientEmail().contains("@")) {
            throw new RuntimeException("Invalid email format");
        }
        
        // BAD: Manual validation
        if(notification.getUserId() == null) {
            throw new RuntimeException("User ID is required");
        }
        
        // BAD: Business logic in service
        notification.setCreatedDate(new Date());
        if(notification.getStatus() == null) {
            notification.setStatus("PENDING");
        }
        if(notification.getRetryCount() == null) {
            notification.setRetryCount(0);
        }
        
        return notificationRepository.save(notification);
    }
    
    public Notification findById(Long id) {
        // BAD: Returns null instead of Optional
        if (id == null) return null;
        return notificationRepository.findById(id).orElse(null);
    }
    
    public List<Notification> findAll() {
        // BAD: No pagination
        return notificationRepository.findAll();
    }
    
    public Notification update(Notification notification) {
        // BAD: Duplicate validation
        if(notification.getMessage() == null || notification.getMessage().isEmpty()) {
            throw new RuntimeException("Message is required");
        }
        
        // BAD: No check if notification exists
        notification.setUpdatedDate(new Date());
        
        return notificationRepository.save(notification);
    }
    
    public void delete(Long id) {
        // BAD: No check if notification exists before deleting
        if (id == null) return;
        notificationRepository.deleteById(id);
    }
    
    public List<Notification> findByUserId(Long userId) {
        return notificationRepository.findByUserId(userId);
    }
    
    public List<Notification> findByStatus(String status) {
        return notificationRepository.findByStatus(status);
    }
    
    public List<Notification> findByRecipientEmail(String email) {
        // BAD: Duplicate email validation
        if(email == null || !email.contains("@")) {
            throw new RuntimeException("Invalid email format");
        }
        return notificationRepository.findByRecipientEmail(email);
    }
    
    // BAD: Duplicate date formatting logic (same as other services)
    public String formatDate(Date date) {
        if(date == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.YEAR) + "-" + 
               String.format("%02d", cal.get(Calendar.MONTH) + 1) + "-" + 
               String.format("%02d", cal.get(Calendar.DAY_OF_MONTH));
    }
    
    // BAD: Duplicate encryption (same as other services)
    private String encryptData(String data) {
        return Base64.getEncoder().encodeToString(data.getBytes());
    }
    
    private String decryptData(String encryptedData) {
        return new String(Base64.getDecoder().decode(encryptedData));
    }
    
    // BAD: Business logic that should be in separate class
    public boolean shouldRetry(Notification notification) {
        if(notification.getRetryCount() == null) return true;
        return notification.getRetryCount() < 3;
    }
    
    // BAD: Duplicate time calculation logic
    public Date calculateNextRetryTime(Notification notification) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        
        int retryCount = notification.getRetryCount() != null ? 
                         notification.getRetryCount() : 0;
        
        // Exponential backoff
        int minutesToAdd = (int) Math.pow(2, retryCount);
        calendar.add(Calendar.MINUTE, minutesToAdd);
        
        return calendar.getTime();
    }
    
    // BAD: More duplicate validation
    public void validateNotification(Notification notification) {
        if(notification.getMessage() == null || notification.getMessage().trim().isEmpty()) {
            throw new RuntimeException("Message cannot be empty");
        }
        
        if(notification.getRecipientEmail() == null || 
           !notification.getRecipientEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new RuntimeException("Invalid email format");
        }
        
        if(notification.getMessage().length() > 1000) {
            throw new RuntimeException("Message too long");
        }
    }
}

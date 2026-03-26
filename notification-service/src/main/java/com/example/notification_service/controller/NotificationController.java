package com.example.notification_service.controller;

import com.example.notification_service.dto.NotificationResponse;
import com.example.notification_service.service.NotificationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {

        logger.info("API HIT: Fetch all notifications");

        List<NotificationResponse> response = notificationService.getAllNotifications();

        logger.debug("Returned {} notifications", response.size());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable Long id) {

        logger.info("API HIT: Fetch notification by id: {}", id);

        NotificationResponse response = notificationService.getNotificationById(id);

        logger.debug("Returning notification for id: {}", id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByUserId(@PathVariable Long userId) {

        logger.info("API HIT: Fetch notifications for userId: {}", userId);

        List<NotificationResponse> response = notificationService.getNotificationsByUserId(userId);

        logger.debug("Returned {} notifications for userId: {}", response.size(), userId);

        return ResponseEntity.ok(response);
    }
}
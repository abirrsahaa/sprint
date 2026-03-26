package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationResponse;
import com.example.notification_service.entity.Notification;
import com.example.notification_service.repository.NotificationRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    public List<NotificationResponse> getNotificationsByUserId(Long userId) {

        logger.info("Fetching notifications for userId: {}", userId);

        List<Notification> notifications = notificationRepository.findByUserId(userId);

        logger.debug("Found {} notifications for userId: {}", notifications.size(), userId);

        return notifications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public NotificationResponse getNotificationById(Long id) {

        logger.info("Fetching notification by id: {}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Notification not found with id: {}", id);
                    return new RuntimeException("Notification not found");
                });

        logger.debug("Notification fetched successfully for id: {}", id);

        return mapToResponse(notification);
    }

    public List<NotificationResponse> getAllNotifications() {

        logger.info("Fetching all notifications");

        List<Notification> notifications = notificationRepository.findAll();

        logger.debug("Total notifications fetched: {}", notifications.size());

        return notifications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private NotificationResponse mapToResponse(Notification notification) {

        logger.trace("Mapping notification entity to response for id: {}", notification.getId());

        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType());
        response.setStatus(notification.getStatus());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }
}
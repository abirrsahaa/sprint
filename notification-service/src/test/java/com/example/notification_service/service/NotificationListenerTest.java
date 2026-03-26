package com.example.notification_service.service;

import com.example.notification_service.dto.PaymentEvent;
import com.example.notification_service.repository.NotificationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // ✅ Required for JUnit 5 + Mockito
public class NotificationListenerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationListener notificationListener;

    @Test
    void testConsumePaymentEvent() {
        PaymentEvent event = new PaymentEvent(1L, 200L, 101L, "SUCCESS");
        notificationListener.consumePaymentEvent(event);

        verify(notificationRepository, times(1)).save(any());
    }
}
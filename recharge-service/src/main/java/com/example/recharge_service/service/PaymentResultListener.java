package com.example.recharge_service.service;

import com.example.recharge_service.repository.RechargeRepository;
import com.example.recharge_service.config.RabbitMQConfig;
import com.example.recharge_service.dto.PaymentEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentResultListener {

    private static final Logger log = LogManager.getLogger(PaymentResultListener.class);

    @Autowired
    private RechargeService rechargeService;

    @Autowired
    private RechargeRepository rechargeRepository;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void handlePaymentEvent(PaymentEvent event) {
        log.info("📥 Received payment event via RabbitMQ: rechargeId={}, status={}", 
                event.getRechargeId(), event.getStatus());
        
        int attempts = 0;
        boolean updated = false;
        
        while (attempts < 3 && !updated) {
            try {
                attempts++;
                rechargeService.updateRechargeStatusFromListener(event.getRechargeId(), event.getStatus());
                updated = true;
                log.info("✅ Recharge status updated successfully for id={} (Attempt {})", 
                        event.getRechargeId(), attempts);
            } catch (Exception e) {
                if (e.getMessage().contains("Recharge not found") && attempts < 3) {
                    log.warn("⏳ Recharge id={} not found yet. Retrying in 200ms... (Attempt {})", 
                            event.getRechargeId(), attempts);
                    try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                } else {
                    log.error("❌ Failed to update recharge status for id={} (Attempt {}): {}", 
                            event.getRechargeId(), attempts, e.getMessage());
                    break;
                }
            }
        }
    }
}

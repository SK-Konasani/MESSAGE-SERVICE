package com.revconnect.messageservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "notification-service", url = "http://localhost:8084/api/notifications") // Adjust URL or use Eureka
public interface NotificationClient {

    @PostMapping("/send")
    void sendNotification(@RequestParam("receiverId") Long receiverId,
                          @RequestParam("senderId") Long senderId,
                          @RequestParam("type") String type,
                          @RequestParam("referenceId") Long referenceId);
}

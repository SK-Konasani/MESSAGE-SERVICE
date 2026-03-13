package com.revconnect.messageservice.client;

import com.revconnect.messageservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "http://localhost:8081/api/users") // Adjust URL or use Eureka
public interface UserClient {

    @GetMapping("/{id}")
    UserDTO getUserById(@PathVariable("id") Long id);

    @GetMapping("/username/{username}")
    UserDTO getUserByUsername(@PathVariable("username") String username);
}

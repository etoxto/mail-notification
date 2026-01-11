package com.company.mail.notification.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.company.mail.notification.entity.NotificationEntity;
import com.company.mail.notification.repository.NotificationRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class NotificationControllerIntegrationTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        notificationRepository.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void returnsNotificationsForUser() throws Exception {
        NotificationEntity entity = new NotificationEntity();
        entity.setUserId("alpha");
        entity.setType("incoming-mail");
        entity.setPayloadJson("{\"subject\":\"Hello\"}");
        entity.setCreatedAt(Instant.now());
        notificationRepository.save(entity);

        mockMvc.perform(get("/notifications").param("userId", "alpha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("incoming-mail"));
    }
}

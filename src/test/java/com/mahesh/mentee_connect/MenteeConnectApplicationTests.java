package com.mahesh.mentee_connect;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.data.mongodb.uri=mongodb://127.0.0.1:27019/mentee_test?serverSelectionTimeoutMS=500",
    "spring.data.mongodb.auto-index-creation=false",
    "app.repair-assignments=false",
    "app.jwtSecret=test-only-isolated-context-secret-with-at-least-thirty-two-bytes",
    "app.jwtExpirationMs=3600000",
    "GEMINI_API_KEY=",
    "spring.main.lazy-initialization=false"
})
class MenteeConnectApplicationTests {

    @Test
    void contextLoads() {
    }

}


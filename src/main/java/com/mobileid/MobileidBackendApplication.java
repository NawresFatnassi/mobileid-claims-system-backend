package com.mobileid;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // ✅ Activer les tasks schedulées
public class MobileidBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MobileidBackendApplication.class, args);
    }
}


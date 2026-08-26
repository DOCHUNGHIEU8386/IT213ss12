package com.example.it213ss12.bai2;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LogisticsMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication app =
                new SpringApplication(LogisticsMcpServerApplication.class);

        // Tắt hoàn toàn Spring Boot Banner để không ghi vào stdout
        app.setBannerMode(Banner.Mode.OFF);

        app.run(args);
    }
}
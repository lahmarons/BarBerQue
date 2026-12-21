package com.barberflow.fileservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * file-service : gère la file d'attente virtuelle (tickets).
 *  - @EnableFeignClients : active les clients OpenFeign (appels synchrones vers salon-service)
 *  - @EnableScheduling   : active les tâches planifiées (clients absents)
 */
@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class FileServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileServiceApplication.class, args);
    }
}

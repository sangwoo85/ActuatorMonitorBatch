package com.wooya.acuatorbatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AcuatorBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcuatorBatchApplication.class, args);
    }

}

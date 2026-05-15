package org.example.swimmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class SwimManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SwimManagerApplication.class, args);
    }
}

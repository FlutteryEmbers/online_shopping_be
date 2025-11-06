package com.example.shoppingapplicationbeckend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

@SpringBootApplication(exclude = {HibernateJpaAutoConfiguration.class})
public class ShoppingApplicationBeckendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShoppingApplicationBeckendApplication.class, args);
    }

}

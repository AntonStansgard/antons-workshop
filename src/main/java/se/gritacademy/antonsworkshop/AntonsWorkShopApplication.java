package se.gritacademy.antonsworkshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@EnableScheduling
@SpringBootApplication
public class AntonsWorkShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntonsWorkShopApplication.class, args);
        System.out.println(new BCryptPasswordEncoder().encode("admin123"));
    }


}

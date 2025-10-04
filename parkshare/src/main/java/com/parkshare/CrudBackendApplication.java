package com.parkshare;

import com.parkshare.model.ParkingSlot;
import com.parkshare.model.UserAccount;
import com.parkshare.repository.ParkingSlotRepository;
import com.parkshare.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class CrudBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(CrudBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(ParkingSlotRepository slots, UserRepository users, BCryptPasswordEncoder enc) {
        return args -> {
            if (slots.count() == 0) {
                slots.save(new ParkingSlot(null, "Downtown A1", "Small", true, 150.0));
                slots.save(new ParkingSlot(null, "Mall B2", "Medium", true, 200.0));
                slots.save(new ParkingSlot(null, "Airport C3", "Large", true, 300.0));
            }
            users.findByEmail("admin@parkshare.local")
                    .orElseGet(() -> users.save(new UserAccount(null, "Admin",
                            "admin@parkshare.local", enc.encode("admin123"), "ADMIN")));
        };
    }
}

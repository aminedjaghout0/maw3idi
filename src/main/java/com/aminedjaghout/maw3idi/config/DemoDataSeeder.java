package com.aminedjaghout.maw3idi.config;

import com.aminedjaghout.maw3idi.entity.*;
import com.aminedjaghout.maw3idi.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Seeds a ready-to-explore demo business in the development profile so
 * that the booking page and dashboard can be tried immediately:
 *
 *   Public booking page  →  /booking.html?slug=salon-nour
 *   Owner dashboard      →  /dashboard.html   (demo@maw3idi.dz / demo1234)
 *
 * Disabled in production (profile "prod"): real data only.
 */
@Configuration
@Profile("!prod")
public class DemoDataSeeder {

    @Bean
    CommandLineRunner seedDemoData(UserAccountRepository userRepository,
                                   BusinessRepository businessRepository,
                                   ServiceOfferingRepository serviceRepository,
                                   BusinessHoursRepository hoursRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return; // never touch an existing database
            }

            Business salon = Business.builder()
                    .slug("salon-nour")
                    .name("Salon Nour — Guelma")
                    .description("Hair, beard and beauty services. Book your slot online — no waiting, no phone calls.")
                    .phone("0550 12 34 56")
                    .address("Rue des Jardins, Guelma, Algeria")
                    .build();
            businessRepository.save(salon);

            userRepository.save(UserAccount.builder()
                    .email("demo@maw3idi.dz")
                    .passwordHash(passwordEncoder.encode("demo1234"))
                    .fullName("Nour Benali")
                    .business(salon)
                    .build());

            for (DayOfWeek day : DayOfWeek.values()) {
                boolean closed = day == DayOfWeek.SUNDAY;
                hoursRepository.save(BusinessHours.builder()
                        .business(salon)
                        .dayOfWeek(day)
                        .openTime(closed ? null : LocalTime.of(9, 0))
                        .closeTime(closed ? null : LocalTime.of(17, 0))
                        .build());
            }

            ServiceOffering haircut = ServiceOffering.builder()
                    .business(salon).name("Haircut")
                    .description("Classic cut, wash included")
                    .durationMinutes(30).price(new BigDecimal("800")).build();
            ServiceOffering beard = ServiceOffering.builder()
                    .business(salon).name("Beard trim")
                    .description("Trim & shape")
                    .durationMinutes(20).price(new BigDecimal("500")).build();
            ServiceOffering coloring = ServiceOffering.builder()
                    .business(salon).name("Hair coloring")
                    .description("Full color treatment")
                    .durationMinutes(90).price(new BigDecimal("2500")).build();
            serviceRepository.saveAll(List.of(haircut, beard, coloring));
        };
    }
}

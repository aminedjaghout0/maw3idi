package com.aminedjaghout.maw3idi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Maw3idi — appointment &amp; booking platform for local businesses.
 *
 * <p>Businesses register an account and get a public booking page
 * (addressed by a slug, e.g. /booking/{slug}); their clients pick a
 * service and a free time slot; owners manage everything through a
 * JWT-protected dashboard API.</p>
 */
@SpringBootApplication
public class Maw3idiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Maw3idiApplication.class, args);
    }
}

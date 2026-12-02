package com.aminedjaghout.maw3idi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/** Smoke test: the Spring context must start with the H2 dev configuration. */
@SpringBootTest
@TestPropertySource(properties = {
        "app.jwt.secret=test-secret-key-for-maw3idi-0123456789abcdef"
})
class Maw3idiApplicationTests {

    @Test
    void contextLoads() {
        // If the context starts, all auto-configurations and beans are valid.
    }
}

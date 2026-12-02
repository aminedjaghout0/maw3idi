package com.aminedjaghout.maw3idi.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** URL-slug derivation: accent- and symbol-safe. */
class AuthServiceTest {

    @Test
    void slugify_stripsAccentsAndSymbols() {
        assertThat(AuthService.slugify("Salon Nour & Co!")).isEqualTo("salon-nour-co");
        assertThat(AuthService.slugify("Café des Amis")).isEqualTo("cafe-des-amis");
        assertThat(AuthService.slugify("  Dr. Bensalem  ")).isEqualTo("dr-bensalem");
        assertThat(AuthService.slugify("مركز الأمل")).isEqualTo("business"); // defensive fallback
    }
}

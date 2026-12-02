package com.aminedjaghout.maw3idi.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full end-to-end journey over real HTTP semantics (MockMvc):
 * register → set hours → create service → public availability →
 * book → conflict on double booking → owner lists & confirms →
 * dashboard numbers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.jwt.secret=test-secret-key-for-maw3idi-0123456789abcdef"
})
class BookingFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private static final String REGISTER_JSON = """
            {
              "businessName": "Salon Nour",
              "email": "nour@test.dz",
              "password": "password123",
              "fullName": "Nour Benali",
              "phone": "0550 12 34 56",
              "address": "Rue des Jardins, Guelma"
            }""";

    private static final String WEEK_OPEN_9_TO_17 = """
            [
              {"dayOfWeek":"MONDAY","openTime":"09:00:00","closeTime":"17:00:00"},
              {"dayOfWeek":"TUESDAY","openTime":"09:00:00","closeTime":"17:00:00"},
              {"dayOfWeek":"WEDNESDAY","openTime":"09:00:00","closeTime":"17:00:00"},
              {"dayOfWeek":"THURSDAY","openTime":"09:00:00","closeTime":"17:00:00"},
              {"dayOfWeek":"FRIDAY","openTime":"09:00:00","closeTime":"17:00:00"},
              {"dayOfWeek":"SATURDAY","openTime":"09:00:00","closeTime":"17:00:00"},
              {"dayOfWeek":"SUNDAY","openTime":"09:00:00","closeTime":"17:00:00"}
            ]""";

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private String registerAndGetToken() throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType("application/json").content(REGISTER_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.businessSlug").value("salon-nour"))
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(
                result.getResponse().getContentAsString(), "$.token");
    }

    @Test
    void fullBookingJourney() throws Exception {
        String token = registerAndGetToken();

        // 1. Set opening hours: every day 09:00-17:00.
        mvc.perform(put("/api/business-hours")
                        .header("Authorization", bearer(token))
                        .contentType("application/json").content(WEEK_OPEN_9_TO_17))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)));

        // 2. Create a 30-minute service.
        mvc.perform(post("/api/services")
                        .header("Authorization", bearer(token))
                        .contentType("application/json")
                        .content("""
                                {"name":"Haircut","description":"Classic cut",
                                 "durationMinutes":30,"price":10.5}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true));

        // 3. Public page shows the business and its service.
        mvc.perform(get("/api/public/salon-nour"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Salon Nour"))
                .andExpect(jsonPath("$.services", hasSize(1)));

        // 4. Availability on a future date: 09:00..16:30 => 31 free slots
        //    (30-min service: the last start that fits is 16:30).
        LocalDate futureDate = LocalDate.now().plusDays(3);
        MvcResult avail = mvc.perform(get("/api/public/salon-nour/availability")
                        .param("serviceId", "1").param("date", futureDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slots", hasSize(31)))
                .andReturn();

        // 5. Book 10:00 (public, no auth header).
        mvc.perform(post("/api/public/salon-nour/appointments")
                        .contentType("application/json")
                        .content(("""
                                {"serviceId":1,"date":"%s","startTime":"10:00:00",
                                 "clientName":"Amine D.","clientPhone":"0555 00 00 00",
                                 "clientEmail":"amine@example.com","notes":"Prefers short cut"}""")
                                .formatted(futureDate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.endTime").value("10:30:00"));

        // 6. Availability shrinks by the 3 overlapping grid slots
        //    (09:45 runs into the booking, then 10:00 and 10:15).
        mvc.perform(get("/api/public/salon-nour/availability")
                        .param("serviceId", "1").param("date", futureDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slots", hasSize(28)));

        // 7. Double booking the exact slot -> 409 Conflict.
        mvc.perform(post("/api/public/salon-nour/appointments")
                        .contentType("application/json")
                        .content(("""
                                {"serviceId":1,"date":"%s","startTime":"10:00:00",
                                 "clientName":"Someone Else","clientPhone":"0666 00 00 00"}""")
                                .formatted(futureDate)))
                .andExpect(status().isConflict());

        // 8. Owner lists the appointment inbox.
        MvcResult list = mvc.perform(get("/api/appointments")
                        .header("Authorization", bearer(token))
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn();

        // 9. Owner confirms it.
        mvc.perform(patch("/api/appointments/1/status")
                        .header("Authorization", bearer(token))
                        .contentType("application/json").content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // 10. Dashboard reflects the confirmed booking (in 3 days => next 7 days).
        mvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingConfirmations").value(0))
                .andExpect(jsonPath("$.next7DaysAppointments").value(
                        greaterThanOrEqualTo(1)));

        // 11. Another business cannot see or touch this data (tenant isolation).
        MvcResult gymRegister = mvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {"businessName":"Gym Plus","email":"gym@test.dz",
                                 "password":"password123","fullName":"Gym Owner"}"""))
                .andExpect(status().isCreated())
                .andReturn();
        String gymToken = com.jayway.jsonpath.JsonPath.read(
                gymRegister.getResponse().getContentAsString(), "$.token");

        // The gym's service list is empty…
        mvc.perform(get("/api/services").header("Authorization", bearer(gymToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // …and the gym owner cannot manage Salon Nour's appointment (404).
        mvc.perform(patch("/api/appointments/1/status")
                        .header("Authorization", bearer(gymToken))
                        .contentType("application/json").content("{\"status\":\"CANCELLED\"}"))
                .andExpect(status().isNotFound());
    }
}

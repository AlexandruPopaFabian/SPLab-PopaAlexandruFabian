package com.festival.eventplanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class EventTreeNonRegressionTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void fullWorkflowAddViewSummaryAndValidation() throws Exception {
        // 1. <add> Event
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Timisoara Music Fest",
                                  "location": "Parcul Rozelor",
                                  "startDate": "2026-07-15"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Timisoara Music Fest"));

        // 2. <add> Stage
        mockMvc.perform(post("/api/events/1/stages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Main Stage",
                                  "capacity": 5000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        // 3. <add> Slot
        mockMvc.perform(post("/api/stages/1/slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Concert Main Artist",
                                  "startTime": "21:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        // 4. <add> LeafItems: cost + durata
        mockMvc.perform(post("/api/slots/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "PRODUCTION_COST",
                                  "label": "Sistem sunet",
                                  "numericValue": 2000.0
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/slots/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "DURATION",
                                  "label": "Durata concert",
                                  "numericValue": 90
                                }
                                """))
                .andExpect(status().isCreated());

        // 5. Verificare Chain of Responsibility -> HTTP 400
        mockMvc.perform(post("/api/slots/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "PRODUCTION_COST",
                                  "label": "Cost negativ",
                                  "numericValue": -50.0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // 6. Verificare suprapunere orara -> HTTP 400
        mockMvc.perform(post("/api/stages/1/slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Slot suprapus",
                                  "startTime": "22:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // 7. <view> arbore complet
        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stages[0].name").value("Main Stage"))
                .andExpect(jsonPath("$.stages[0].slots[0].items.length()").value(2));

        // 8. <summary> calculat prin Visitor
        mockMvc.perform(get("/api/events/1/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stagesCount").value(1))
                .andExpect(jsonPath("$.slotsCount").value(1))
                .andExpect(jsonPath("$.leafItemsCount").value(2))
                .andExpect(jsonPath("$.totalCost").value(2000.0))
                .andExpect(jsonPath("$.totalDurationMinutes").value(90));
    }
}
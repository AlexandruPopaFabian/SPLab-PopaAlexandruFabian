package com.festival.eventplanner;

import com.festival.eventplanner.dto.*;
import com.festival.eventplanner.model.*;
import com.festival.eventplanner.service.EventTreeService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class RemoteDatabaseIntegrationTest {

    @DynamicPropertySource
    static void configureRemotePostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("DB_URL"));
        registry.add("spring.datasource.username", () -> System.getenv("DB_USERNAME"));
        registry.add("spring.datasource.password", () -> System.getenv("DB_PASSWORD"));
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired
    private EventTreeService eventTreeService;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @Transactional
    void remotePostgresSavesReadsAndSummarizesTree() {
        Event event = eventTreeService.addEvent(
                new CreateEventRequest("Cloud Smoke Test Fest", "Timisoara", LocalDate.of(2026, 8, 20))
        );
        Stage stage = eventTreeService.addStage(
                event.getId(), new CreateStageRequest("Cloud Main Stage", 1000)
        );
        Slot slot = eventTreeService.addSlot(
                stage.getId(), new CreateSlotRequest("Soundcheck", "18:00")
        );
        eventTreeService.addLeafItem(
                slot.getId(), new CreateLeafItemRequest(LeafType.PRODUCTION_COST, "Audio", null, 750.0)
        );
        eventTreeService.addLeafItem(
                slot.getId(), new CreateLeafItemRequest(LeafType.DURATION, "Durata", null, 45.0)
        );

        // Trimite datele in PostgreSQL si goleste cache-ul L1 pentru a forta citirea reala din Neon
        entityManager.flush();
        entityManager.clear();

        Event reloaded = eventTreeService.getEventTree(event.getId());
        assertNotNull(reloaded.getId());
        assertEquals("Cloud Smoke Test Fest", reloaded.getName());

        TreeSummaryResponse summary = eventTreeService.getEventSummary(event.getId());
        assertEquals(1, summary.stagesCount());
        assertEquals(1, summary.slotsCount());
        assertEquals(2, summary.leafItemsCount());
        assertEquals(750.0, summary.totalCost(), 0.001);
        assertEquals(45, summary.totalDurationMinutes());
    }
}
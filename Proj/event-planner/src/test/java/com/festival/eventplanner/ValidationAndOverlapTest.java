package com.festival.eventplanner;

import com.festival.eventplanner.dto.CreateLeafItemRequest;
import com.festival.eventplanner.dto.CreateSlotRequest;
import com.festival.eventplanner.model.*;
import com.festival.eventplanner.pattern.chain.*;
import com.festival.eventplanner.repository.*;
import com.festival.eventplanner.service.EventTreeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidationAndOverlapTest {

    private LeafValidationHandler chain;

    @Mock private EventRepository eventRepository;
    @Mock private StageRepository stageRepository;
    @Mock private SlotRepository slotRepository;
    @Mock private LeafItemRepository leafItemRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    private EventTreeService service;

    @BeforeEach
    void setUp() {
        chain = new RequiredValueHandler();
        chain.setNext(new PositiveNumericHandler())
                .setNext(new DurationLimitHandler());

        service = new EventTreeService(
                eventRepository, stageRepository, slotRepository, leafItemRepository, eventPublisher
        );
    }

    @Test
    void chainAcceptsValidCostAndNote() {
        assertDoesNotThrow(() -> chain.validate(
                new CreateLeafItemRequest(LeafType.PRODUCTION_COST, "Audio", null, 500.0)
        ));
        assertDoesNotThrow(() -> chain.validate(
                new CreateLeafItemRequest(LeafType.TECH_NOTE, "Rider", "Consola digitala", null)
        ));
    }

    @Test
    void chainRejectsMissingRequiredFields() {
        assertThrows(IllegalArgumentException.class, () -> chain.validate(
                new CreateLeafItemRequest(LeafType.TECH_NOTE, "Rider", "   ", null)
        ));
        assertThrows(IllegalArgumentException.class, () -> chain.validate(
                new CreateLeafItemRequest(LeafType.PRODUCTION_COST, "Audio", null, null)
        ));
    }

    @Test
    void chainRejectsNegativeCostAndInvalidDuration() {
        assertThrows(IllegalArgumentException.class, () -> chain.validate(
                new CreateLeafItemRequest(LeafType.PRODUCTION_COST, "Invalid", null, -50.0)
        ));
        assertThrows(IllegalArgumentException.class, () -> chain.validate(
                new CreateLeafItemRequest(LeafType.DURATION, "Zero", null, 0.0)
        ));
        assertThrows(IllegalArgumentException.class, () -> chain.validate(
                new CreateLeafItemRequest(LeafType.DURATION, "Prea lung", null, 601.0)
        ));
    }

    @Test
    void addSlotRejectsOverlappingIntervalOnSameStage() {
        Event event = new Event("Fest", "Parc", LocalDate.of(2026, 7, 15));
        Stage stage = new Stage("Main Stage", 5000, event);
        Slot existing = new Slot("Concert A", "21:00", stage);
        LeafItem dur = new LeafItem(LeafType.DURATION, "Durata A", null, 90.0, existing);

        if (!stage.getSlots().contains(existing)) stage.getSlots().add(existing);
        if (!existing.getItems().contains(dur)) existing.getItems().add(dur);

        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));

        // 22:00 pica in interiorul intervalului 21:00 - 22:30
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.addSlot(1L, new CreateSlotRequest("Concert B", "22:00"))
        );
        assertTrue(ex.getMessage().contains("Suprapunere"));
    }

    @Test
    void addSlotRejectsInvalidTimeFormat() {
        Event event = new Event("Fest", "Parc", LocalDate.of(2026, 7, 15));
        Stage stage = new Stage("Main Stage", 5000, event);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));

        assertThrows(IllegalArgumentException.class, () ->
                service.addSlot(1L, new CreateSlotRequest("Concert B", "25:99"))
        );
    }
}
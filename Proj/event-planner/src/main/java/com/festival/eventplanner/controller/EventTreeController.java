package com.festival.eventplanner.controller;

import com.festival.eventplanner.dto.*;
import com.festival.eventplanner.model.*;
import com.festival.eventplanner.pattern.observer.TreeSseBroadcaster;
import com.festival.eventplanner.service.EventTreeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EventTreeController {

    private final EventTreeService eventTreeService;
    private final TreeSseBroadcaster sseBroadcaster;

    public EventTreeController(EventTreeService eventTreeService, TreeSseBroadcaster sseBroadcaster) {
        this.eventTreeService = eventTreeService;
        this.sseBroadcaster = sseBroadcaster;
    }

    // Stream live pentru browser (Server-Sent Events)
    @GetMapping(value = "/events/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamTreeUpdates() {
        return sseBroadcaster.subscribe();
    }

    // 1. <add> Event (Nivel 1)
    @PostMapping("/events")
    public ResponseEntity<Event> createEvent(@RequestBody CreateEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventTreeService.addEvent(request));
    }

    // 2. <add> Stage la un Event (Nivel 2)
    @PostMapping("/events/{eventId}/stages")
    public ResponseEntity<Stage> addStage(@PathVariable Long eventId,
                                          @RequestBody CreateStageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventTreeService.addStage(eventId, request));
    }

    // 3. <add> Slot la un Stage (Nivel 3)
    @PostMapping("/stages/{stageId}/slots")
    public ResponseEntity<Slot> addSlot(@PathVariable Long stageId,
                                        @RequestBody CreateSlotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventTreeService.addSlot(stageId, request));
    }

    // 4. <add> LeafItem la un Slot (Nivel 4)
    @PostMapping("/slots/{slotId}/items")
    public ResponseEntity<LeafItem> addLeafItem(@PathVariable Long slotId,
                                                @RequestBody CreateLeafItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventTreeService.addLeafItem(slotId, request));
    }

    // Prinde erorile de validare din Chain of Responsibility si intoarce HTTP 400 curat
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleValidationError(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    // ==================== <VIEW> ====================

    @GetMapping("/events")
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventTreeService.getAllEvents());
    }

    @GetMapping("/events/{eventId}")
    public ResponseEntity<Event> viewEventTree(@PathVariable Long eventId) {
        return ResponseEntity.ok(eventTreeService.getEventTree(eventId));
    }

    @GetMapping("/stages/{stageId}")
    public ResponseEntity<Stage> viewStageSubtree(@PathVariable Long stageId) {
        return ResponseEntity.ok(eventTreeService.getStageSubtree(stageId));
    }

    @GetMapping("/slots/{slotId}")
    public ResponseEntity<Slot> viewSlotSubtree(@PathVariable Long slotId) {
        return ResponseEntity.ok(eventTreeService.getSlotSubtree(slotId));
    }

    // ==================== <SUMMARY> ====================

    @GetMapping("/events/{eventId}/summary")
    public ResponseEntity<TreeSummaryResponse> getEventSummary(@PathVariable Long eventId) {
        return ResponseEntity.ok(eventTreeService.getEventSummary(eventId));
    }

    @GetMapping("/stages/{stageId}/summary")
    public ResponseEntity<TreeSummaryResponse> getStageSummary(@PathVariable Long stageId) {
        return ResponseEntity.ok(eventTreeService.getStageSummary(stageId));
    }

    @GetMapping("/slots/{slotId}/summary")
    public ResponseEntity<TreeSummaryResponse> getSlotSummary(@PathVariable Long slotId) {
        return ResponseEntity.ok(eventTreeService.getSlotSummary(slotId));
    }
}

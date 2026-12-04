package com.festival.eventplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.festival.eventplanner.pattern.composite.FestivalComponent;
import com.festival.eventplanner.pattern.visitor.FestivalVisitor;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "slots")
public class Slot implements FestivalComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // ex: "Soundcheck" sau "Concert Subcarpati"

    private String startTime; // ex: "20:00"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    @JsonIgnore
    private Stage stage;

    @OneToMany(mappedBy = "slot", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LeafItem> items = new ArrayList<>();

    public Slot() {}

    public Slot(String name, String startTime, Stage stage) {
        this.name = name;
        this.startTime = startTime;
        this.stage = stage;
    }

    @Override
    public double calculateCost() {
        return items.stream().mapToDouble(LeafItem::calculateCost).sum();
    }

    @Override
    public int calculateDuration() {
        return items.stream().mapToInt(LeafItem::calculateDuration).sum();
    }

    @Override
    public void accept(FestivalVisitor visitor) {
        visitor.visitSlot(this);
        for (LeafItem item : items) {
            item.accept(visitor);
        }
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @Override
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public Stage getStage() { return stage; }
    public void setStage(Stage stage) { this.stage = stage; }

    public List<LeafItem> getItems() { return items; }
    public void setItems(List<LeafItem> items) { this.items = items; }
}
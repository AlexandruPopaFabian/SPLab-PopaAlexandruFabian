package com.festival.eventplanner.model;

import com.festival.eventplanner.pattern.composite.FestivalComponent;
import com.festival.eventplanner.pattern.visitor.FestivalVisitor;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Event implements FestivalComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String location;
    private LocalDate startDate;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Stage> stages = new ArrayList<>();

    public Event() {}

    public Event(String name, String location, LocalDate startDate) {
        this.name = name;
        this.location = location;
        this.startDate = startDate;
    }

    @Override
    public double calculateCost() {
        return stages.stream().mapToDouble(Stage::calculateCost).sum();
    }

    @Override
    public int calculateDuration() {
        return stages.stream().mapToInt(Stage::calculateDuration).sum();
    }

    @Override
    public void accept(FestivalVisitor visitor) {
        visitor.visitEvent(this);
        for (Stage stage : stages) {
            stage.accept(visitor);
        }
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @Override
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public List<Stage> getStages() { return stages; }
    public void setStages(List<Stage> stages) { this.stages = stages; }
}
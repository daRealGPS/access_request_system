package io.github.darealgps.access_request_system.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "provisioning_events")
public class ProvisioningEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "access_request_id", nullable = false)
    private AccessRequest accessRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private AppUser actor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProvisioningAction action;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "event_at", nullable = false, updatable = false)
    private Instant eventAt;

    public ProvisioningEvent() {
    }

    @PrePersist
    public void onCreate() {
        if (eventAt == null) {
            eventAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public AccessRequest getAccessRequest() {
        return accessRequest;
    }

    public void setAccessRequest(AccessRequest accessRequest) {
        this.accessRequest = accessRequest;
    }

    public AppUser getActor() {
        return actor;
    }

    public void setActor(AppUser actor) {
        this.actor = actor;
    }

    public ProvisioningAction getAction() {
        return action;
    }

    public void setAction(ProvisioningAction action) {
        this.action = action;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getEventAt() {
        return eventAt;
    }
}
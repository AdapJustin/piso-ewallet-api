package com.ja.projects.pisoewalletapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.Instant;

@MappedSuperclass
public abstract class AuditableEntity {

    @Column(name = "dtime_created", nullable = false, updatable = false)
    private Instant dtimeCreated;

    @Column(name = "dtime_updated", nullable = false)
    private Instant dtimeUpdated;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        dtimeCreated = now;
        dtimeUpdated = now;
    }

    @PreUpdate
    protected void onUpdate() {
        dtimeUpdated = Instant.now();
    }

    public Instant getDtimeCreated() {
        return dtimeCreated;
    }

    public void setDtimeCreated(Instant dtimeCreated) {
        this.dtimeCreated = dtimeCreated;
    }

    public Instant getDtimeUpdated() {
        return dtimeUpdated;
    }

    public void setDtimeUpdated(Instant dtimeUpdated) {
        this.dtimeUpdated = dtimeUpdated;
    }
}

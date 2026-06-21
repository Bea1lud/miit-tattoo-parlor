package com.tatto.model;

import java.time.OffsetDateTime;


public class Session {

    private int sessionId;

    private OffsetDateTime sessionDate;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;

    private Boolean sessionStatus;

    private int clientId;
    private int masterId;


    public Session(int sessionId,
                   OffsetDateTime sessionDate,
                   OffsetDateTime startTime,
                   OffsetDateTime endTime,
                   Boolean sessionStatus,
                   int clientId,
                   int masterId) {
        this.sessionId = sessionId;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.sessionStatus = sessionStatus;
        this.clientId = clientId;
        this.masterId = masterId;
    }

    public Session(OffsetDateTime sessionDate,
                   OffsetDateTime startTime,
                   OffsetDateTime endTime,
                   Boolean sessionStatus,
                   int clientId,
                   int masterId) {
        this(0,
                sessionDate,
                startTime,
                endTime,
                sessionStatus,
                clientId,
                masterId);
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public OffsetDateTime getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(OffsetDateTime sessionDate) {
        this.sessionDate = sessionDate;
    }

    public OffsetDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(OffsetDateTime startTime) {
        this.startTime = startTime;
    }

    public OffsetDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(OffsetDateTime endTime) {
        this.endTime = endTime;
    }

    public Boolean getSessionStatus() {
        return sessionStatus;
    }

    public void setSessionStatus(Boolean sessionStatus) {
        this.sessionStatus = sessionStatus;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public int getMasterId() {
        return masterId;
    }

    public void setMasterId(int masterId) {
        this.masterId = masterId;
    }

    @Override
    public String toString() {
        return String.format(
                "Session{id=%d, clientId=%d, masterId=%d, status=%s}",
                sessionId,
                clientId,
                masterId,
                sessionStatus
        );
    }
}
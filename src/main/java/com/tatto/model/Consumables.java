package com.tatto.model;


public class Consumables {

    private int consumablesId;
    private String consumableItem;
    private double remainingVolume;
    private int sessionId;


    public Consumables(int consumablesId,
                       String consumableItem,
                       double remainingVolume,
                       int sessionId) {
        this.consumablesId = consumablesId;
        this.consumableItem = consumableItem;
        this.remainingVolume = remainingVolume;
        this.sessionId = sessionId;
    }

    public Consumables(String consumableItem,
                       double remainingVolume,
                       int sessionId) {
        this(0,
                consumableItem,
                remainingVolume,
                sessionId);
    }

    public int getConsumablesId() {
        return consumablesId;
    }

    public void setConsumablesId(int consumablesId) {
        this.consumablesId = consumablesId;
    }

    public String getConsumableItem() {
        return consumableItem;
    }

    public void setConsumableItem(String consumableItem) {
        this.consumableItem = consumableItem;
    }

    public double getRemainingVolume() {
        return remainingVolume;
    }

    public void setRemainingVolume(double remainingVolume) {
        this.remainingVolume = remainingVolume;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    @Override
    public String toString() {
        return String.format(
                "Consumables{id=%d, item='%s', volume=%.2f, sessionId=%d}",
                consumablesId,
                consumableItem,
                remainingVolume,
                sessionId
        );
    }
}
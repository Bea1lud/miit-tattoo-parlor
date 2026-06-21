package com.tatto.model;

/**
 * Стиль работы мастера.
 */
public class WorkStyle {

    private int workstyleId;
    private String workstyleName;
    private int masterId;

    public WorkStyle(int workstyleId,
                     String workstyleName,
                     int masterId) {
        this.workstyleId = workstyleId;
        this.workstyleName = workstyleName;
        this.masterId = masterId;
    }

    public WorkStyle(String workstyleName,
                     int masterId) {
        this(0, workstyleName, masterId);
    }

    public int getWorkstyleId() {
        return workstyleId;
    }

    public void setWorkstyleId(int workstyleId) {
        this.workstyleId = workstyleId;
    }

    public String getWorkstyleName() {
        return workstyleName;
    }

    public void setWorkstyleName(String workstyleName) {
        this.workstyleName = workstyleName;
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
                "WorkStyle{id=%d, name='%s', masterId=%d}",
                workstyleId,
                workstyleName,
                masterId
        );
    }
}
package com.tatto.model;

import java.math.BigDecimal;


public class Sketch {

    private int sketchId;
    private int sketchDifficult;
    private BigDecimal approximateCost;
    private String sketchPhoto;
    private String sketchName;
    private int workstyleId;

    public Sketch(int sketchId,
                  int sketchDifficult,
                  BigDecimal approximateCost,
                  String sketchPhoto,
                  String sketchName,
                  int workstyleId) {
        this.sketchId = sketchId;
        this.sketchDifficult = sketchDifficult;
        this.approximateCost = approximateCost;
        this.sketchPhoto = sketchPhoto;
        this.sketchName = sketchName;
        this.workstyleId = workstyleId;
    }

    public Sketch(int sketchDifficult,
                  BigDecimal approximateCost,
                  String sketchPhoto,
                  String sketchName,
                  int workstyleId) {
        this(0,
                sketchDifficult,
                approximateCost,
                sketchPhoto,
                sketchName,
                workstyleId);
    }

    public int getSketchId() {
        return sketchId;
    }

    public void setSketchId(int sketchId) {
        this.sketchId = sketchId;
    }

    public int getSketchDifficult() {
        return sketchDifficult;
    }

    public void setSketchDifficult(int sketchDifficult) {
        this.sketchDifficult = sketchDifficult;
    }

    public BigDecimal getApproximateCost() {
        return approximateCost;
    }

    public void setApproximateCost(BigDecimal approximateCost) {
        this.approximateCost = approximateCost;
    }

    public String getSketchPhoto() {
        return sketchPhoto;
    }

    public void setSketchPhoto(String sketchPhoto) {
        this.sketchPhoto = sketchPhoto;
    }

    public String getSketchName() {
        return sketchName;
    }

    public void setSketchName(String sketchName) {
        this.sketchName = sketchName;
    }

    public int getWorkstyleId() {
        return workstyleId;
    }

    public void setWorkstyleId(int workstyleId) {
        this.workstyleId = workstyleId;
    }

    @Override
    public String toString() {
        return String.format(
                "Sketch{id=%d, name='%s', difficulty=%d, cost=%s, workStyleId=%d}",
                sketchId,
                sketchName,
                sketchDifficult,
                approximateCost,
                workstyleId
        );
    }
}
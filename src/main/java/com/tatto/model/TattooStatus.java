package com.tatto.model;


public class TattooStatus {

    private int tattooId;

    private int sketchId;
    private int sessionId;

    private double percentWork;

    private String masterComment;
    private String resultPhoto;

    public TattooStatus(int tattooId,
                        int sketchId,
                        int sessionId,
                        double percentWork,
                        String masterComment,
                        String resultPhoto) {

        this.tattooId = tattooId;
        this.sketchId = sketchId;
        this.sessionId = sessionId;
        this.percentWork = percentWork;
        this.masterComment = masterComment;
        this.resultPhoto = resultPhoto;
    }

    public TattooStatus(int sketchId,
                        int sessionId,
                        double percentWork,
                        String masterComment,
                        String resultPhoto) {

        this(0,
                sketchId,
                sessionId,
                percentWork,
                masterComment,
                resultPhoto);
    }

    public int getTattooId() {
        return tattooId;
    }

    public void setTattooId(int tattooId) {
        this.tattooId = tattooId;
    }

    public int getSketchId() {
        return sketchId;
    }

    public void setSketchId(int sketchId) {
        this.sketchId = sketchId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public double getPercentWork() {
        return percentWork;
    }

    public void setPercentWork(double percentWork) {
        this.percentWork = percentWork;
    }

    public String getMasterComment() {
        return masterComment;
    }

    public void setMasterComment(String masterComment) {
        this.masterComment = masterComment;
    }

    public String getResultPhoto() {
        return resultPhoto;
    }

    public void setResultPhoto(String resultPhoto) {
        this.resultPhoto = resultPhoto;
    }

    @Override
    public String toString() {
        return String.format(
                "TattooStatus{id=%d, sketchId=%d, sessionId=%d, progress=%.2f%%}",
                tattooId,
                sketchId,
                sessionId,
                percentWork
        );
    }
}
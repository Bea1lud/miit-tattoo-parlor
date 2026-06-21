package com.tatto.model;

public class Disease {

    private int diseaseId;
    private String nameOfDisease;


    public Disease(int diseaseId,
                   String nameOfDisease) {
        this.diseaseId = diseaseId;
        this.nameOfDisease = nameOfDisease;
    }

    public Disease(String nameOfDisease) {
        this(0, nameOfDisease);
    }

    public int getDiseaseId() {
        return diseaseId;
    }

    public void setDiseaseId(int diseaseId) {
        this.diseaseId = diseaseId;
    }

    public String getNameOfDisease() {
        return nameOfDisease;
    }

    public void setNameOfDisease(String nameOfDisease) {
        this.nameOfDisease = nameOfDisease;
    }

    @Override
    public String toString() {
        return String.format(
                "Disease{id=%d, name='%s'}",
                diseaseId,
                nameOfDisease
        );
    }
}
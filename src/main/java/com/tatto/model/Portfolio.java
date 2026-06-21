package com.tatto.model;

public class Portfolio {

    private int portfolioId;
    private short numberOfWorks;
    private short workExperience;
    private int masterId;

    public Portfolio(int portfolioId,
                     short numberOfWorks,
                     short workExperience,
                     int masterId) {
        this.portfolioId = portfolioId;
        this.numberOfWorks = numberOfWorks;
        this.workExperience = workExperience;
        this.masterId = masterId;
    }

    public Portfolio(short numberOfWorks,
                     short workExperience,
                     int masterId) {
        this(0,
                numberOfWorks,
                workExperience,
                masterId);
    }

    public int getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(int portfolioId) {
        this.portfolioId = portfolioId;
    }

    public short getNumberOfWorks() {
        return numberOfWorks;
    }

    public void setNumberOfWorks(short numberOfWorks) {
        this.numberOfWorks = numberOfWorks;
    }

    public short getWorkExperience() {
        return workExperience;
    }

    public void setWorkExperience(short workExperience) {
        this.workExperience = workExperience;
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
                "Portfolio{id=%d, works=%d, experience=%d, masterId=%d}",
                portfolioId,
                numberOfWorks,
                workExperience,
                masterId
        );
    }
}
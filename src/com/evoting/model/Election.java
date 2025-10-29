package com.evoting.model;

import java.sql.Timestamp;

/**
 * Election Model
 */
public class Election {
    private int electionId;
    private String electionName;
    private String description;
    private Timestamp startDate;
    private Timestamp endDate;
    private String status;
    
    // Constructors
    public Election() {}
    
    public Election(int electionId, String electionName, String description, 
                   Timestamp startDate, Timestamp endDate, String status) {
        this.electionId = electionId;
        this.electionName = electionName;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }
    
    // Getters and Setters
    public int getElectionId() {
        return electionId;
    }
    
    public void setElectionId(int electionId) {
        this.electionId = electionId;
    }
    
    public String getElectionName() {
        return electionName;
    }
    
    public void setElectionName(String electionName) {
        this.electionName = electionName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Timestamp getStartDate() {
        return startDate;
    }
    
    public void setStartDate(Timestamp startDate) {
        this.startDate = startDate;
    }
    
    public Timestamp getEndDate() {
        return endDate;
    }
    
    public void setEndDate(Timestamp endDate) {
        this.endDate = endDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "Election{" +
                "electionId=" + electionId +
                ", electionName='" + electionName + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
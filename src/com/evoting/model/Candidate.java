package com.evoting.model;

/**
 * Candidate Model
 */
public class Candidate {
    private int candidateId;
    private int electionId;
    private String candidateName;
    private String partyName;
    private String description;
    
    // Constructors
    public Candidate() {}
    
    public Candidate(int candidateId, int electionId, String candidateName, 
                    String partyName, String description) {
        this.candidateId = candidateId;
        this.electionId = electionId;
        this.candidateName = candidateName;
        this.partyName = partyName;
        this.description = description;
    }
    
    // Getters and Setters
    public int getCandidateId() {
        return candidateId;
    }
    
    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }
    
    public int getElectionId() {
        return electionId;
    }
    
    public void setElectionId(int electionId) {
        this.electionId = electionId;
    }
    
    public String getCandidateName() {
        return candidateName;
    }
    
    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }
    
    public String getPartyName() {
        return partyName;
    }
    
    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    @Override
    public String toString() {
        return candidateId + ". " + candidateName + " (" + partyName + ")";
    }
}
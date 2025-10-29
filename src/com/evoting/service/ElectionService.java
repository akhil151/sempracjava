package com.evoting.service;

import com.evoting.config.DatabaseConfig;
import com.evoting.model.Election;
import com.evoting.model.Candidate;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Election Management Service
 */
public class ElectionService {
    
    /**
     * Get all available elections
     */
    public List<Election> getAllElections() {
        List<Election> elections = new ArrayList<>();
        String query = "SELECT * FROM elections ORDER BY election_id DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Election election = new Election();
                election.setElectionId(rs.getInt("election_id"));
                election.setElectionName(rs.getString("election_name"));
                election.setDescription(rs.getString("description"));
                election.setStartDate(rs.getTimestamp("start_date"));
                election.setEndDate(rs.getTimestamp("end_date"));
                election.setStatus(rs.getString("status"));
                elections.add(election);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching elections: " + e.getMessage());
        }
        
        return elections;
    }
    
    /**
     * Get candidates for a specific election
     */
    public List<Candidate> getCandidates(int electionId) {
        List<Candidate> candidates = new ArrayList<>();
        String query = "SELECT * FROM candidates WHERE election_id = ? ORDER BY candidate_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, electionId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Candidate candidate = new Candidate();
                candidate.setCandidateId(rs.getInt("candidate_id"));
                candidate.setElectionId(rs.getInt("election_id"));
                candidate.setCandidateName(rs.getString("candidate_name"));
                candidate.setPartyName(rs.getString("party_name"));
                candidate.setDescription(rs.getString("description"));
                candidates.add(candidate);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching candidates: " + e.getMessage());
        }
        
        return candidates;
    }
    
    /**
     * Create new election (Admin only)
     */
    public boolean createElection(String name, String description, String startDate, 
                                 String endDate, int createdBy) {
        String query = "INSERT INTO elections (election_name, description, start_date, end_date, created_by) " +
                      "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setString(3, startDate);
            stmt.setString(4, endDate);
            stmt.setInt(5, createdBy);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error creating election: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Add candidate to election (Admin only)
     */
    public boolean addCandidate(int electionId, String candidateName, 
                               String partyName, String description) {
        String query = "INSERT INTO candidates (election_id, candidate_name, party_name, description) " +
                      "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, electionId);
            stmt.setString(2, candidateName);
            stmt.setString(3, partyName);
            stmt.setString(4, description);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding candidate: " + e.getMessage());
            return false;
        }
    }
}
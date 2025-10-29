package com.evoting.service;

import com.evoting.config.DatabaseConfig;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;


public class VotingService {
    
    
    public boolean hasVoted(int userId, int electionId) {
        String query = "SELECT COUNT(*) FROM votes WHERE user_id = ? AND election_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, electionId);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking vote status: " + e.getMessage());
        }
        
        return false;
    }
    
    
    public boolean castVote(int userId, int electionId, int candidateId) {
        // Check if already voted
        if (hasVoted(userId, electionId)) {
            System.out.println("You have already voted in this election!");
            return false;
        }
        
        String query = "INSERT INTO votes (election_id, user_id, candidate_id) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, electionId);
            stmt.setInt(2, userId);
            stmt.setInt(3, candidateId);
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                // Log the vote action
                logVoteAction(userId, electionId, "VOTE_CAST");
                System.out.println("\n✓ Vote cast successfully!");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error casting vote: " + e.getMessage());
        }
        
        return false;
    }
    
    
    public Map<String, Integer> getResults(int electionId) {
        Map<String, Integer> results = new HashMap<>();
        
        String query = "SELECT c.candidate_name, COUNT(v.vote_id) as vote_count " +
                      "FROM candidates c " +
                      "LEFT JOIN votes v ON c.candidate_id = v.candidate_id " +
                      "WHERE c.election_id = ? " +
                      "GROUP BY c.candidate_id, c.candidate_name " +
                      "ORDER BY vote_count DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, electionId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String candidateName = rs.getString("candidate_name");
                int voteCount = rs.getInt("vote_count");
                results.put(candidateName, voteCount);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching results: " + e.getMessage());
        }
        
        return results;
    }
    
    
    public int getTotalVotes(int electionId) {
        String query = "SELECT COUNT(*) FROM votes WHERE election_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, electionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching total votes: " + e.getMessage());
        }
        
        return 0;
    }
    
    
    private void logVoteAction(int userId, int electionId, String action) {
        String query = "INSERT INTO audit_logs (user_id, action, details) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            stmt.setString(2, action);
            stmt.setString(3, "Vote cast in election ID: " + electionId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Logging error: " + e.getMessage());
        }
    }
}
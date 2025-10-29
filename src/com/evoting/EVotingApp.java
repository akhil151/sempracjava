package com.evoting;

import com.evoting.config.DatabaseConfig;
import com.evoting.model.User;
import com.evoting.model.Election;
import com.evoting.model.Candidate;
import com.evoting.service.AuthService;
import com.evoting.service.ElectionService;
import com.evoting.service.VotingService;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * E-Voting System - Main Console Application
 */
public class EVotingApp {
    
    private static Scanner scanner = new Scanner(System.in);
    private static AuthService authService = new AuthService();
    private static ElectionService electionService = new ElectionService();
    private static VotingService votingService = new VotingService();
    private static User currentUser = null;
    
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("   WELCOME TO E-VOTING SYSTEM");
        System.out.println("═══════════════════════════════════════════\n");
        
        // Test database connection
        if (DatabaseConfig.getConnection() == null) {
            System.err.println("Failed to connect to database. Exiting...");
            return;
        }
        
        boolean running = true;
        
        while (running) {
            if (currentUser == null) {
                showLoginMenu();
            } else {
                if ("ADMIN".equals(currentUser.getRole())) {
                    showAdminMenu();
                } else {
                    showVoterMenu();
                }
            }
        }
        
        DatabaseConfig.closeConnection();
        scanner.close();
    }
    
    /**
     * Display login menu
     */
    private static void showLoginMenu() {
        System.out.println("\n┌─────────────────────────────┐");
        System.out.println("│       MAIN MENU             │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│ 1. Login                    │");
        System.out.println("│ 2. Register as Voter        │");
        System.out.println("│ 3. Exit                     │");
        System.out.println("└─────────────────────────────┘");
        System.out.print("\nEnter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                System.out.println("\nThank you for using E-Voting System!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice! Please try again.");
        }
    }
    
    /**
     * Handle user login
     */
    private static void login() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        currentUser = authService.login(username, password);
        
        if (currentUser != null) {
            System.out.println("\n✓ Login successful!");
            System.out.println("Welcome, " + currentUser.getFullName() + "!");
        } else {
            System.out.println("\n✗ Invalid username or password!");
        }
    }
    
    /**
     * Handle user registration
     */
    private static void register() {
        System.out.println("\n=== VOTER REGISTRATION ===");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password (min 6 characters): ");
        String password = scanner.nextLine().trim();
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        
        if (authService.register(username, password, fullName, email)) {
            System.out.println("\n✓ Registration successful! Please login.");
        } else {
            System.out.println("\n✗ Registration failed!");
        }
    }
    
    /**
     * Display voter menu
     */
    private static void showVoterMenu() {
        System.out.println("\n┌─────────────────────────────┐");
        System.out.println("│       VOTER MENU            │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│ 1. View Elections           │");
        System.out.println("│ 2. Cast Vote                │");
        System.out.println("│ 3. View Results             │");
        System.out.println("│ 4. Logout                   │");
        System.out.println("└─────────────────────────────┘");
        System.out.print("\nEnter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                viewElections();
                break;
            case 2:
                castVote();
                break;
            case 3:
                viewResults();
                break;
            case 4:
                logout();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }
    
    /**
     * Display admin menu
     */
    private static void showAdminMenu() {
        System.out.println("\n┌─────────────────────────────┐");
        System.out.println("│       ADMIN MENU            │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│ 1. View All Elections       │");
        System.out.println("│ 2. Create Election          │");
        System.out.println("│ 3. Add Candidate            │");
        System.out.println("│ 4. View Results             │");
        System.out.println("│ 5. Logout                   │");
        System.out.println("└─────────────────────────────┘");
        System.out.print("\nEnter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                viewElections();
                break;
            case 2:
                createElection();
                break;
            case 3:
                addCandidate();
                break;
            case 4:
                viewResults();
                break;
            case 5:
                logout();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }
    
    /**
     * View all elections
     */
    private static void viewElections() {
        System.out.println("\n=== AVAILABLE ELECTIONS ===");
        List<Election> elections = electionService.getAllElections();
        
        if (elections.isEmpty()) {
            System.out.println("No elections available.");
            return;
        }
        
        for (Election election : elections) {
            System.out.println("\n" + election.getElectionId() + ". " + election.getElectionName());
            System.out.println("   Status: " + election.getStatus());
            System.out.println("   Description: " + election.getDescription());
        }
    }
    
    /**
     * Cast vote in an election
     */
    private static void castVote() {
        System.out.println("\n=== CAST YOUR VOTE ===");
        
        List<Election> elections = electionService.getAllElections();
        if (elections.isEmpty()) {
            System.out.println("No elections available.");
            return;
        }
        
        // Display elections
        for (Election election : elections) {
            System.out.println(election.getElectionId() + ". " + election.getElectionName());
        }
        
        System.out.print("\nSelect election ID: ");
        int electionId = getIntInput();
        
        // Check if already voted
        if (votingService.hasVoted(currentUser.getUserId(), electionId)) {
            System.out.println("\n✗ You have already voted in this election!");
            return;
        }
        
        // Display candidates
        List<Candidate> candidates = electionService.getCandidates(electionId);
        if (candidates.isEmpty()) {
            System.out.println("No candidates available for this election.");
            return;
        }
        
        System.out.println("\n=== CANDIDATES ===");
        for (Candidate candidate : candidates) {
            System.out.println(candidate);
            System.out.println("   " + candidate.getDescription());
        }
        
        System.out.print("\nSelect candidate ID to vote: ");
        int candidateId = getIntInput();
        
        System.out.print("Confirm your vote? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if ("yes".equals(confirm)) {
            votingService.castVote(currentUser.getUserId(), electionId, candidateId);
        } else {
            System.out.println("Vote cancelled.");
        }
    }
    
    /**
     * View election results
     */
    private static void viewResults() {
        System.out.println("\n=== ELECTION RESULTS ===");
        
        List<Election> elections = electionService.getAllElections();
        if (elections.isEmpty()) {
            System.out.println("No elections available.");
            return;
        }
        
        for (Election election : elections) {
            System.out.println(election.getElectionId() + ". " + election.getElectionName());
        }
        
        System.out.print("\nSelect election ID to view results: ");
        int electionId = getIntInput();
        
        Map<String, Integer> results = votingService.getResults(electionId);
        int totalVotes = votingService.getTotalVotes(electionId);
        
        System.out.println("\n─────────────────────────────────────");
        System.out.println("Total Votes Cast: " + totalVotes);
        System.out.println("─────────────────────────────────────");
        
        if (results.isEmpty()) {
            System.out.println("No votes cast yet.");
        } else {
            for (Map.Entry<String, Integer> entry : results.entrySet()) {
                double percentage = totalVotes > 0 ? (entry.getValue() * 100.0 / totalVotes) : 0;
                System.out.printf("%-30s: %3d votes (%.1f%%)\n", 
                    entry.getKey(), entry.getValue(), percentage);
            }
        }
        System.out.println("─────────────────────────────────────");
    }
    
    /**
     * Create new election (Admin only)
     */
    private static void createElection() {
        System.out.println("\n=== CREATE NEW ELECTION ===");
        System.out.print("Election Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Description: ");
        String description = scanner.nextLine().trim();
        System.out.print("Start Date (YYYY-MM-DD HH:MM:SS): ");
        String startDate = scanner.nextLine().trim();
        System.out.print("End Date (YYYY-MM-DD HH:MM:SS): ");
        String endDate = scanner.nextLine().trim();
        
        if (electionService.createElection(name, description, startDate, endDate, currentUser.getUserId())) {
            System.out.println("\n✓ Election created successfully!");
        } else {
            System.out.println("\n✗ Failed to create election!");
        }
    }
    
    /**
     * Add candidate to election (Admin only)
     */
    private static void addCandidate() {
        System.out.println("\n=== ADD CANDIDATE ===");
        
        List<Election> elections = electionService.getAllElections();
        for (Election election : elections) {
            System.out.println(election.getElectionId() + ". " + election.getElectionName());
        }
        
        System.out.print("\nSelect election ID: ");
        int electionId = getIntInput();
        System.out.print("Candidate Name: ");
        String candidateName = scanner.nextLine().trim();
        System.out.print("Party Name: ");
        String partyName = scanner.nextLine().trim();
        System.out.print("Description: ");
        String description = scanner.nextLine().trim();
        
        if (electionService.addCandidate(electionId, candidateName, partyName, description)) {
            System.out.println("\n✓ Candidate added successfully!");
        } else {
            System.out.println("\n✗ Failed to add candidate!");
        }
    }
    
    /**
     * Logout current user
     */
    private static void logout() {
        System.out.println("\nLogging out...");
        currentUser = null;
        System.out.println("✓ Logged out successfully!");
    }
    
    /**
     * Get integer input with error handling
     */
    private static int getIntInput() {
        try {
            int value = Integer.parseInt(scanner.nextLine().trim());
            return value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
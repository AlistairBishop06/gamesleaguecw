import gamesleague.*;
import java.util.Arrays;

public class MasterTestApp {
    public static void main(String[] args) {
        System.out.println("Master Test App for GamesLeague");

        // Variables for easy modification
        String ownerEmail = "owner@test.com";
        String ownerUsername = "Owner";
        String ownerFullName = "Test Owner";
        String ownerPhone = "+44123456789";

        String player1Email = "player1@test.com";
        String player1Username = "Player1";
        String player1FullName = "Test Player 1";
        String player1Phone = "+44123456780";

        String player2Email = "player2@test.com";
        String player2Username = "Player2";
        String player2FullName = "Test Player 2";
        String player2Phone = "+44123456781";

        String leagueName = "Test League";
        GameType gameType = GameType.WORDMASTER;

        try {
            GamesLeague gl = new GamesLeague();

            // Create players
            System.out.println("Creating players...");
            int ownerId = gl.createPlayer(ownerEmail, ownerUsername, ownerFullName, ownerPhone);
            System.out.println("Created owner with ID: " + ownerId);
            int player1Id = gl.createPlayer(player1Email, player1Username, player1FullName, player1Phone);
            System.out.println("Created player1 with ID: " + player1Id);
            int player2Id = gl.createPlayer(player2Email, player2Username, player2FullName, player2Phone);
            System.out.println("Created player2 with ID: " + player2Id);

            // Create league
            System.out.println("Creating league...");
            int leagueId = gl.createLeague(ownerId, leagueName, gameType);
            System.out.println("Created new league with ID: " + leagueId);

            // Invite players to league
            System.out.println("Inviting players to league...");
            gl.invitePlayerToLeague(leagueId, player1Email);
            System.out.println("Invited player1 to league");
            gl.invitePlayerToLeague(leagueId, player2Email);
            System.out.println("Invited player2 to league");

            // Accept invites
            System.out.println("Players accepting invites...");
            gl.acceptInviteToLeague(leagueId, player1Id);
            System.out.println("Player1 accepted invite");
            gl.acceptInviteToLeague(leagueId, player2Id);
            System.out.println("Player2 accepted invite");

            // Set league start date
            int today = (int)DateProvider.now().toEpochDay();
            gl.setLeagueStartDate(leagueId, today);
            System.out.println("League started on day: " + today);
            System.out.println("Current league status: " + gl.getLeagueStatus(leagueId));

            // Simulate scores
            System.out.println("Simulating scores...");
            int[] leaguePlayers = gl.getLeaguePlayers(leagueId);
            int[] scores = new int[leaguePlayers.length];
            for (int i = 0; i < leaguePlayers.length; i++) {
                if (leaguePlayers[i] == player1Id) {
                    scores[i] = 10;  // Score for player1
                    System.out.println("Player1 scored 10 points");
                } else if (leaguePlayers[i] == player2Id) {
                    scores[i] = 15;  // Score for player2
                    System.out.println("Player2 scored 15 points");
                }
            }
            System.out.println("Registering scores: " + Arrays.toString(scores));
            gl.registerDayScores(today, leagueId, scores);

            // Get and display rankings
            System.out.println("Calculating rankings...");
            int[] rankings = gl.getWeekRanking(leagueId, today);
            System.out.println("Rankings: " + Arrays.toString(rankings));
            for (int i = 0; i < rankings.length; i++) {
                System.out.println("Rank " + (i + 1) + ": Player ID " + rankings[i]);
            }

            // Test player activity management
            System.out.println("Testing player activity management...");
            gl.setLeaguePlayerInactive(leagueId, player1Id);
            System.out.println("Player1 set to inactive");
            System.out.println("Player1 active status: " + gl.isLeaguePlayerActive(leagueId, player1Id));
            gl.setLeaguePlayerActive(leagueId, player1Id);
            System.out.println("Player1 reactivated");
            System.out.println("Player1 active status after reactivation: " + gl.isLeaguePlayerActive(leagueId, player1Id));

            // Test owner management
            System.out.println("Testing owner management...");
            gl.addOwner(leagueId, player1Id);
            System.out.println("Player1 added as owner");
            gl.removeOwner(leagueId, player1Id);
            System.out.println("Player1 removed as owner");

            // Test league closure
            System.out.println("Testing league closure...");
            int offset = 7;
            int endDate = today + offset;
            gl.setLeagueEndDate(leagueId, endDate);
            System.out.println("League end date set to day: " + endDate + ". Meaning it will close in " + offset + " days");
            System.out.println("League status after setting end date: " + gl.getLeagueStatus(leagueId));
            
            // Set custom current day to simulate future date
            gl.setCustomCurrentDay(endDate + 1); // One day after end date
            java.time.LocalDate futureDate = java.time.LocalDate.ofEpochDay(endDate + 1);
            System.out.println("League status after moving to " + futureDate + " (1 day after end date): " + gl.getLeagueStatus(leagueId));
            
            // Clear custom current day after test
            gl.clearCustomCurrentDay();

            // Test league deletion
            System.out.println("Testing league deletion...");
            gl.removeLeague(leagueId);
            System.out.println("League deleted successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

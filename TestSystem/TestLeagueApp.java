import gamesleague.*;

public class TestLeagueApp {
    public static void main(String[] args) {
        System.out.println("Testing GamesLeague methods for league management");
        GamesLeague gl = new GamesLeague();

        try {
            // Create test players
            int ownerId = gl.createPlayer("owner@test.com", "Owner", "Test Owner", "+44123456789");
            int player1Id = gl.createPlayer("player1@test.com", "Player1", "Test Player 1", "+44123456780");
            int player2Id = gl.createPlayer("player2@test.com", "Player2", "Test Player 2", "+44123456781");

            // Test league creation
            int leagueId = gl.createLeague(ownerId, "Test League", GameType.WORDMASTER);
            System.out.println("Created new league with id: " + leagueId);

            // Test inviting players
            gl.invitePlayerToLeague(leagueId, "player1@test.com");
            gl.invitePlayerToLeague(leagueId, "player2@test.com");
            System.out.println("Invited players to league");

            // Test accepting invites
            gl.acceptInviteToLeague(leagueId, player1Id);
            gl.acceptInviteToLeague(leagueId, player2Id);
            System.out.println("Players accepted invites");

            // Test league status management
            System.out.println("Initial league status: " + gl.getLeagueStatus(leagueId));
            
            int today = (int)DateProvider.now().toEpochDay();
            gl.setLeagueStartDate(leagueId, today);
            System.out.println("League status after start: " + gl.getLeagueStatus(leagueId));

            // Test player activity management
            gl.setLeaguePlayerInactive(leagueId, player1Id);
            System.out.println("Player1 active status: " + gl.isLeaguePlayerActive(leagueId, player1Id));
            gl.setLeaguePlayerActive(leagueId, player1Id);
            System.out.println("Player1 active status after reactivation: " + gl.isLeaguePlayerActive(leagueId, player1Id));

            // Test owner management
            gl.addOwner(leagueId, player1Id);
            gl.removeOwner(leagueId, player1Id);
            System.out.println("Tested owner management");

            // Test league closure
            gl.setLeagueEndDate(leagueId, today + 7);
            System.out.println("League status after setting end date: " + gl.getLeagueStatus(leagueId));

            // Test league reset
            gl.resetLeague(leagueId);
            System.out.println("League status after reset: " + gl.getLeagueStatus(leagueId));

            // Test league cloning
            int clonedLeagueId = gl.cloneLeague(leagueId, "Cloned Test League");
            System.out.println("Created cloned league with id: " + clonedLeagueId);

        } catch (Exception e) {
            System.out.println("Test failed with exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

import gamesleague.*;
import java.util.Arrays;

public class TestRankingApp {
    public static void main(String[] args) {
        // Create a new GamesLeague instance
        GamesLeague league = new GamesLeague();

        try {
            // Create some players
            int player1Id = league.createPlayer("player1@example.com", "PlayerOne", "Alice", "1234567890");
            int player2Id = league.createPlayer("player2@example.com", "PlayerTwo", "Bob", "0987654321");

            // Create a new league using the GamesLeague system
            int leagueId = league.createLeague(player1Id, "Test League", GameType.DICEROLL);

            // Add player2 to the league (player1 is already a member as owner)
            league.invitePlayerToLeague(leagueId, "player2@example.com");
            league.acceptInviteToLeague(leagueId, player2Id);

            // Set up league dates - start from today
            int currentDay = (int)DateProvider.now().toEpochDay();
            league.setLeagueStartDate(leagueId, currentDay);

            // Get the players in the league to ensure correct order
            int[] leaguePlayers = league.getLeaguePlayers(leagueId);
            System.out.println("League players: " + Arrays.toString(leaguePlayers));

            // Create scores array matching the order of players
            int[] scores = new int[leaguePlayers.length];
            for (int i = 0; i < leaguePlayers.length; i++) {
                if (leaguePlayers[i] == player1Id) {
                    scores[i] = 10;  // Score for player1
                } else if (leaguePlayers[i] == player2Id) {
                    scores[i] = 15;  // Score for player2
                }
            }
            System.out.println("Registering scores: " + Arrays.toString(scores));

            // Register the scores
            league.registerDayScores(currentDay, leagueId, scores);

            // Get and display the rankings
            int[] rankings = league.getWeekRanking(leagueId, currentDay);
            System.out.println("Rankings: " + Arrays.toString(rankings));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

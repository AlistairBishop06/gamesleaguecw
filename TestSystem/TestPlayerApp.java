import gamesleague.*;
import java.util.Arrays;

public class TestPlayerApp  {
        public static void main(String[] args) {
            System.out.println("Testing GamesLeague methods for player management");
            GamesLeague gl = new GamesLeague();
            int newPlayerId = gl.createPlayer("noone@noone.com", "Phil", "Philip Lewis", "+44796123456");
            System.out.println("Created new player with id: " + newPlayerId);
            System.out.println("Player list: " + Arrays.toString(gl.getPlayerIds()));
        }
}
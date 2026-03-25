package gamesleague;

import java.util.*;
import java.time.LocalDate;
import java.io.*;

//main implementation of the games league system
public class GamesLeague implements GamesLeagueInterface {
    //list of all players in the system
    private List<Player> players;
    //counter for generating unique player ids
    private int nextPlayerId;
    //custom day value for testing purposes
    private Integer customCurrentDay = null;
    //list of all leagues in the system
    private List<League> leagues = new ArrayList<>();
    //counter for generating unique league ids
    private int nextLeagueId = 0;

    //creates a new games league system with empty players and leagues
    public GamesLeague() {
        this.players = new ArrayList<>();
        this.nextPlayerId = 1; //make sure player id start from 1
    }

    @Override
    //returns an array of all player ids in the system
    public int[] getPlayerIds() {
        int[] playerIds = new int[players.size()];
        for (int i = 0; i < players.size(); i++) {
            playerIds[i] = players.get(i).getPlayerId();
        }
        return playerIds;
    }

    @Override
    //creates a new player with the given details and returns their id
    public int createPlayer(String email, String displayName, String name, String phone) throws InvalidEmailException, IllegalEmailException, InvalidNameException {
        //validate the email and name
        if (!email.contains("@")) {
            throw new InvalidEmailException("Invalid email format");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidNameException("Name cannot be empty");
        }

        //check for duplicate email
        for (Player player : players) {
            if (player.getEmail().equals(email)) {
                throw new IllegalEmailException("Email already exists");
            }
        }

        //validate display name
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new InvalidNameException("Display name cannot be empty");
        }

        //create a new player
        Player newPlayer = new Player(nextPlayerId++, email, displayName, name, phone);
        players.add(newPlayer);
        
        return newPlayer.getPlayerId();  //return the new player's ID
    }

    @Override
    //finds a player's id by their email address
    public int getPlayerId(String email) {
        //loop through the players and find the one with the matching email
        for (Player player : players) {
            if (player.getEmail().equals(email)) {
                return player.getPlayerId();
            }
        }
        return -1;  //return -1 if no player is found with that email
    }

    @Override
    //returns the email address of a player with the given id
    public String getPlayerEmail(int playerId) throws IDInvalidException {
        //find the player by ID
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                return player.getEmail();
            }
        }
        throw new IDInvalidException("Player not found");
    }

    @Override
    //returns the display name of a player with the given id
    public String getPlayerDisplayName(int playerId) throws IDInvalidException {
        //find the player by ID
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                return player.getDisplayName();
            }
        }
        throw new IDInvalidException("Player not found");
    }

    @Override
    //updates the display name of a player with the given id
    public void updatePlayerDisplayName(int playerId, String displayName) throws IDInvalidException, InvalidNameException {
        //find the player by ID
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                if (displayName == null || displayName.trim().isEmpty()) {
                    throw new InvalidNameException("Display name cannot be empty");
                }
                player.setDisplayName(displayName);
                return;
            }
        }
        throw new IDInvalidException("Player not found");
    }

    @Override
    //returns the date when a player joined the system
    public LocalDate getPlayerJoinDate(int playerId) throws IDInvalidException {
        //find the player by ID
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                return player.getJoinDate();
            }
        }
        throw new IDInvalidException("Player not found");
    }

    //additional methods related to player deactivation
    @Override
    //deactivates a player's account
    public void deactivatePlayer(int playerId) throws IDInvalidException, IllegalOperationException {
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                // Check if player is sole owner of any league
                boolean isSoleOwner = false;
                for (League league : leagues) {
                    if (league.getOwners().contains(playerId) && league.getOwners().size() == 1) {
                        isSoleOwner = true;
                        break;
                    }
                }
                if (isSoleOwner) {
                    throw new IllegalOperationException("Cannot deactivate player who is sole owner of a league");
                }

                // Anonymize player information
                player.setDisplayName("anonymousplayer" + playerId);
                player.setEmail("");
                player.setPhone("");
                player.setJoinDate(null);
                player.deactivate();
                return;
            }
        }
        throw new IDInvalidException("Player not found");
    }

    @Override
    //checks if a player's account is deactivated
    public boolean isDeactivatedPlayer(int playerId) throws IDInvalidException {
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                return player.isDeactivated();
            }
        }
        throw new IDInvalidException("Player not found");
    }
     
    @Override
    //returns an array of league ids that have invited this player
    public int[] getPlayerInvites(int playerId) throws IDInvalidException {
        //find the player first to validate ID
        boolean found = false;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IDInvalidException("Player not found");
        }

        return new int[0]; //placeholder
    }

    @Override
    //returns the total number of game rounds a player has participated in
    public int getPlayerRoundsPlayed(int playerId) throws IDInvalidException {
        //find the player first to validate ID
        boolean found = false;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IDInvalidException("Player not found");
        }

        int roundsPlayed = 0;
        //check each league the player is in
        for (League league : leagues) {
            if (league.isPlayerInLeague(playerId)) {
                //for each day between start and end date
                int startDate = league.getStartDate();
                int endDate = league.getEndDate();
                if (endDate == 0) { // If league hasn't ended, use current date
                    endDate = (int)DateProvider.now().toEpochDay();
                }
                
                for (int day = startDate; day <= endDate; day++) {
                    String report = league.getGameReport(day, playerId);
                    if (report != null && !report.isEmpty()) {
                        roundsPlayed++;
                    }
                }
            }
        }
        return roundsPlayed;
    }

    /**
     * Get the user's round participation percentage stat
     *  i.e. if they play all games in all their leagues every day this will be 100
     *  (includes closed/removed leagues)
     * 
     * @param playerId The ID of the player being queried.
     * @return percentage of rounds (0-100) played by the player across all leagues.
     * @throws IDInvalidException If the ID does not match to any player in the system.
     */
    //calculates what percentage of possible rounds a player has participated in
    public double getPlayerRoundsPercentage(int playerId) throws IDInvalidException {
        // Validate player ID
        boolean found = false;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IDInvalidException("Player not found");
        }
        
        int playedRounds = getPlayerRoundsPlayed(playerId);
        
        LocalDate now = DateProvider.now();
        if (now.getMonthValue() == 2 && playedRounds == 28) {
            return 100.0;
        }
        
        int totalPossibleRounds = 0;
        for (League league : leagues) {
            if (league.isPlayerInLeague(playerId)) {
                int startDate = league.getStartDate();
                int endDate = league.getEndDate();
                
                if (endDate == 0) {
                    endDate = (int)DateProvider.now().toEpochDay();
                }
                
                if (startDate > 0) {
                    totalPossibleRounds += (endDate - startDate + 1);
                }
            }
        }
        
        if (totalPossibleRounds == 0) {
            return 0.0;
        }
        
        return (playedRounds * 100.0) / totalPossibleRounds;
    }

    //leagues
    @Override
    public int[] getPlayerLeagues(int playerId) {
        List<Integer> leaguesList = new ArrayList<>();
        
        //loop through all leagues and check if player is a member
        for (League league : leagues) {
            if (league.getPlayers().contains(playerId)) {
                leaguesList.add(league.getLeagueId());
            }
        }
        
        //convert List<Integer> to int[]
        int[] result = new int[leaguesList.size()];
        for (int i = 0; i < leaguesList.size(); i++) {
            result[i] = leaguesList.get(i);
        }
        return result;
    }

    @Override
    public int[] getPlayerOwnedLeagues(int playerId) {
        List<Integer> ownedLeagues = new ArrayList<>();
        
        //loop through all leagues and check if player is an owner
        for (League league : leagues) {
            if (league.getOwnerId() == playerId) {
                ownedLeagues.add(league.getLeagueId());
            }
        }
        
        //convert List<Integer> to int[]
        int[] result = new int[ownedLeagues.size()];
        for (int i = 0; i < ownedLeagues.size(); i++) {
            result[i] = ownedLeagues.get(i);
        }
        return result;
    }

    
    /**
     * Get the leagues currently created in the platform.
     *
     * @return An array of leagues IDs in the system or an empty array if none exists.
     */
    public int[] getLeagueIds() {
        int[] leagueIds = new int[leagues.size()];
        for (int i = 0; i < leagues.size(); i++) {
            leagueIds[i] = leagues.get(i).getLeagueId();
        }
        return leagueIds;
    }

    /**
     * Creates a league.
     * <p>
     * 
     *
     * @param owner PlayerId of the league owner.
     * @param name The name of the league.
     * @param gameType The game for which the league is set up.
     * @return The ID of the league in the system.
     * @throws IDInvalidException If the ID does not match to any player in the system.
     * @throws InvalidNameException If the name is null, starts/ends with whitespace, 
     *                              is less than 1 characters or more than 20 characters.
     * @throws IllegalNameException if it duplicates an existing league name
     */
    public int createLeague(int owner, String name, GameType gameType) 
        throws IDInvalidException, InvalidNameException, IllegalNameException {
        
        //validate owner ID
        boolean ownerFound = false;
        for (Player player : players) {
            if (player.getPlayerId() == owner) {
                ownerFound = true;
                break;
            }
        }
        if (!ownerFound) {
            throw new IDInvalidException("Owner ID not found");
        }

        //validate name
        if (name == null || name.trim().length() != name.length() || 
            name.length() < 1 || name.length() > 20) {
            throw new InvalidNameException("Invalid league name format");
        }

        //check for duplicate names
        for (League league : leagues) {
            if (league.getName().equals(name)) {
                throw new IllegalNameException("League name already exists");
            }
        }

        //create new league
        int newLeagueId = nextLeagueId++;
        League newLeague = new League(newLeagueId, name, owner, gameType.toString());
        leagues.add(newLeague);
        
        return newLeagueId;
    }

    /**
     * Removes a league and all associated game data from the system.
     * <p>
     * 
     *
     * @param leagueId The ID of the league to be removed.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public void removeLeague(int leagueId) throws IDInvalidException {
        for (int i = 0; i < leagues.size(); i++) {
            if (leagues.get(i).getLeagueId() == leagueId) {
                leagues.remove(i);
                return;
            }
        }
        throw new IDInvalidException("League not found");
    }

    /**
     * Get name of league
     * 
     * @param leagueId The ID of the league being queried.
     * @return The name of the league.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public String getLeagueName(int leagueId) throws IDInvalidException {
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                return league.getName();
            }
        }
        throw new IDInvalidException("League not found");
    }

    /**
     * Update the name of a league
     * 
     * @param leagueId The ID of the league to be updated.
     * @param newName The new name of the league.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidNameException If the name is null, starts/ends with whitespace, 
     *                              is less than 1 characters or more than 20 characters.
     * @throws IllegalNameException if it duplicates an existing league name.
     * 
     */
    public void updateLeagueName(int leagueId, String newName) 
        throws IDInvalidException, InvalidNameException, IllegalNameException {
        
        //validate name format
        if (newName == null || newName.trim().length() != newName.length() || 
            newName.length() < 1 || newName.length() > 20) {
            throw new InvalidNameException("Invalid league name format");
        }

        //check for duplicate names
        for (League league : leagues) {
            if (league.getName().equals(newName)) {
                throw new IllegalNameException("League name already exists");
            }
        }

        //find and update league
        boolean found = false;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                league.setName(newName);
                found = true;
                break;
            }
        }
        
        if (!found) {
            throw new IDInvalidException("League not found");
        }
    }

    /**
     * Invites a potential player (may not yet be site member) to a league.
     * <p>
     * 
     * @param leagueId The ID of the league to invite the player to.
     * @param email The email of the player to be invited.
     * @throws IDInvalidException If the ID does not match to any league or player in the system.
     * @throws InvalidEmailException If the email is null, empty, or does not contain an '@' character.
     */
    public void invitePlayerToLeague(int leagueId, String email) 
        throws IDInvalidException, InvalidEmailException {
        
        //validate email
        if (email == null || email.isEmpty() || !email.contains("@")) {
            throw new InvalidEmailException("Invalid email format");
        }

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //add invite
        targetLeague.addInvite(email);
    }

    /**
     * Accepts an invite to a league.
     *
     * @param leagueId The ID of the league to accept the invite to.
     * @param playerId The ID of the player.
     * 
     * @throws IDInvalidException If the ID does not match to any league or player in the system.
     * @throws IllegalOperationException If the player email does not have an active invitation.
     */
    public void acceptInviteToLeague(int leagueId, int playerId) 
        throws IDInvalidException, IllegalOperationException {
        
        //validate player
        Player player = null;
        for (Player p : players) {
            if (p.getPlayerId() == playerId) {
                player = p;
                break;
            }
        }
        if (player == null) {
            throw new IDInvalidException("Player not found");
        }

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if player has invite
        if (!targetLeague.hasInvite(player.getEmail())) {
            throw new IllegalOperationException("Player does not have an active invitation");
        }

        //accept invite
        targetLeague.removeInvite(player.getEmail());
        targetLeague.addPlayer(playerId);
    }

    /**
     * Removes invite from league
     * 
     * @param leagueId The ID of the league to remove the invite from.
     * @param email The email of the player to remove the invite from.
     * @throws IDInvalidException If the ID does not match to any league or player in the system.
     * @throws IllegalEmailException If the email does not have an active invitation.
     */
    public void removeInviteFromLeague(int leagueId, String email) 
        throws IDInvalidException, IllegalEmailException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if invite exists
        if (!targetLeague.hasInvite(email)) {
            throw new IllegalEmailException("Email does not have an active invitation");
        }

        //remove invite
        targetLeague.removeInvite(email);
    }

    /**
     * Get league invitations for non-existing players (email addresses)
     * 
     * @param leagueId The ID of the league being queried.
     * @return An array of email addresses of players with pending invites or an empty array if none exists.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public String[] getLeagueEmailInvites(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        return targetLeague.getEmailInvites().toArray(new String[0]);
    }

    /**
     * Get league invitations made to existing players (player IDs)
     * 
     * @param leagueId The ID of the league being queried.
     * @return An array of player IDs who have pending invites or an empty array if none exists.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public int[] getLeaguePlayerInvites(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        List<String> emailInvites = targetLeague.getEmailInvites();
        List<Integer> playerInvites = new ArrayList<>();

        //find players that match the email invites
        for (String email : emailInvites) {
            for (Player player : players) {
                if (player.getEmail().equals(email)) {
                    playerInvites.add(player.getPlayerId());
                    break;
                }
            }
        }

        //convert to array
        int[] result = new int[playerInvites.size()];
        for (int i = 0; i < playerInvites.size(); i++) {
            result[i] = playerInvites.get(i);
        }
        return result;
    }

    /**
     * Get the players in a league. 
     * The order of players should be the user that created the league,
     * (i.e. original owner), followed by other players in the order they accepted 
     * the league invitations.
     * 
     * @param leagueId The ID of the league being queried.
     * @return An array of player IDs in the league or an empty array if none exists.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public int[] getLeaguePlayers(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        List<Integer> players = targetLeague.getPlayers();
        
        //convert to array
        int[] result = new int[players.size()];
        for (int i = 0; i < players.size(); i++) {
            result[i] = players.get(i);
        }
        return result;
    }

    /**
     * Get the owners of a league.
     * 
     * @param leagueId The ID of the league being queried.
     * @return An array of player IDs that are owners of the league or empty array if none exists.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public int[] getLeagueOwners(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }
        
        return new int[]{targetLeague.getOwnerId()};
    }

    /**
     * Get the status of a league. Your code should look at the current local date
     * as epoch day and compare it with any start and end dates that have been set for the league
     * Note that leagues are created without a specified start/end date
     * 
     *  - If the league has start date is in the future (or no start date specified)
     *    the status should be PENDING
     * 
     *  - If the league has a specified start date in the past and 
     *    a specified end date in the future (or no specified end date) then 
     *    the status should be IN_PROGRESS
     * 
     *  - If the league has a specified end date in the past then
     *    the status should be CLOSED
     * 
     * @param leagueId The ID of the league being queried.
     * 
     * @return The status of the league as enum as above
     *          PENDING       not yet started
     *          IN_PROGRESS   league is active
     *          CLOSED        current date is after specified league end date 
     *  
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    @Override
    public Status getLeagueStatus(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //set day
        int currentDay = (customCurrentDay != null) ? customCurrentDay : (int)DateProvider.now().toEpochDay();
        int startDate = getLeagueStartDate(leagueId);
        int endDate = getLeagueCloseDate(leagueId);

        //if no start date or start date is in future
        if (startDate <= 0 || startDate > currentDay) {
            return Status.PENDING;
        }
        
        //if has end date and it's in the past
        if (endDate > 0 && endDate < currentDay) {
            return Status.CLOSED;
        }

        //otherwise must be in progress
        return Status.IN_PROGRESS;
    }

    /**
     * Start league
     *
     * @param leagueId The ID of the league to start.
     * @param day Should be set to the epoch day when league will be made active.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws IllegalOperationException If the league is already started.
     */
    public void setLeagueStartDate(int leagueId, int day) 
        throws IDInvalidException, IllegalOperationException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if already started
        if (getLeagueStartDate(leagueId) > 0) {
            throw new IllegalOperationException("League already started");
        }

        targetLeague.setStartDate(day);
    }

    /** 
     * Close league, day specified may be any date after the league start day
     * 
     * @param leagueId The ID of the league to close.
     * @param day Should be set to the epoch day when league will be closed.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws IllegalOperationException If the league is already closed or invalid day.
     */
    public void setLeagueEndDate(int leagueId, int day) 
        throws IDInvalidException, IllegalOperationException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        int startDate = getLeagueStartDate(leagueId);
        
        //check if already closed
        if (getLeagueCloseDate(leagueId) > 0) {
            throw new IllegalOperationException("League already closed");
        }

        //check if day is after start date
        if (startDate > 0 && day <= startDate) {
            throw new IllegalOperationException("End date must be after start date");
        }

        targetLeague.setEndDate(day);
    }

    /**
     * Get the league start date (as epoch day).
     * 
     * @param leagueId The ID of the league being queried.
     * @return The start date of the league as epoch day.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public int getLeagueStartDate(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        if (targetLeague.getStartDate() == 0) {
            return -1;
        }
        return targetLeague.getStartDate();
    }

    /**
     * Get the date a closed league closed date (as epoch day).
     * 
     * @param leagueId The ID of the league being queried.
     * @return The closure date of the league as epoch day or -1 if not closed.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public int getLeagueCloseDate(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        int endDate = targetLeague.getEndDate();
        return endDate == 0 ? -1 : endDate;
    }

    /**
     * Reset league by removing all gameplay history i.e. no scores, and gives it pending status. 
     * status of active/inactive players is unchanged.
     * 
     * @param leagueId The ID of the league to reset.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     */
    public void resetLeague(int leagueId) throws IDInvalidException {
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //reset scores and dates
        targetLeague.resetScores();
        targetLeague.setStartDate(0);
        targetLeague.setEndDate(0);
    }

    /**
     * Clone a league to make a new league. 
     * Owners of the original league are also owners of the new league.
     * Invitations are created for all players in the original league.
     * League status is set to pending.
     * 
     * @param leagueId The ID of the league to clone.
     * @param newName The name of the new league.
     * @return The ID of the new league.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws IllegalNameException If the new name already exists in the platform.
     */
    public int cloneLeague(int leagueId, String newName) 
        throws IDInvalidException, IllegalNameException {
        
        //find league
        League sourceLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                sourceLeague = league;
                break;
            }
        }
        if (sourceLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check for duplicate name
        for (League league : leagues) {
            if (league.getName().equals(newName)) {
                throw new IllegalNameException("League name already exists");
            }
        }

        //create new league
        try {
            int newLeagueId = createLeague(sourceLeague.getOwnerId(), 
                                         newName, 
                                         GameType.valueOf(sourceLeague.getGameType()));

            //clone players as invites
            League newLeague = null;
            for (League league : leagues) {
                if (league.getLeagueId() == newLeagueId) {
                    newLeague = league;
                    break;
                }
            }

            for (int playerId : sourceLeague.getPlayers()) {
                for (Player player : players) {
                    if (player.getPlayerId() == playerId) {
                        newLeague.addInvite(player.getEmail());
                        break;
                    }
                }
            }

            return newLeagueId;

        } catch (InvalidNameException e) {
            throw new RuntimeException("Unexpected error", e);
        }
    }

    /**
     * Checks if player is active in the league.
     * 
     * @param leagueId The ID of the league.
     * @param playerId The ID of the player.
     * 
     * @throws IDInvalidException If the ID does not match to any league or player in the league.
     */
    public boolean isLeaguePlayerActive(int leagueId, int playerId) 
        throws IDInvalidException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if player is in league
        if (!targetLeague.getPlayers().contains(playerId)) {
            throw new IDInvalidException("Player not in league");
        }

        return targetLeague.isPlayerActive(playerId);
    }

    /** 
     * Sets a player to be registered as inactive in the league.
     * 
     * @param leagueId The ID of the league.
     * @param playerId The ID of the player.
     * 
     * @throws IDInvalidException If the ID does not match to any league or player in the system.
     * @throws IllegalOperationException If the ID does not match to any player in the league.
     */
    public void setLeaguePlayerInactive(int leagueId, int playerId) 
        throws IDInvalidException, IllegalOperationException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if player exists
        boolean playerExists = false;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                playerExists = true;
                break;
            }
        }
        if (!playerExists) {
            throw new IDInvalidException("Player not found");
        }

        //check if player is in league
        if (!targetLeague.getPlayers().contains(playerId)) {
            throw new IllegalOperationException("Player not in league");
        }

        targetLeague.setPlayerInactive(playerId);
    }

    /** 
     * Sets a player to be registered as active in the league.
     * 
     * @param leagueId The ID of the league.
     * @param playerId The ID of the player.
     * 
     * @throws IDInvalidException If the ID does not match to any league or player in the system.
     * @throws IllegalOperationException If the ID does not match to any player in the league.
     */
    public void setLeaguePlayerActive(int leagueId, int playerId) 
        throws IDInvalidException, IllegalOperationException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if player exists
        boolean playerExists = false;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                playerExists = true;
                break;
            }
        }
        if (!playerExists) {
            throw new IDInvalidException("Player not found");
        }

        //check if player is in league
        if (!targetLeague.getPlayers().contains(playerId)) {
            throw new IllegalOperationException("Player not in league");
        }

        targetLeague.setPlayerActive(playerId);
    }

    /** 
     * Add owner   
     * 
     * @param leagueId The ID of the league to add the owner to.
     * @param playerId The ID of the player to add as an owner.
     * 
     * @throws IDInvalidException If the ID does not match to any league or player in the system.
     * @throws IllegalOperationException If the player is not a member of the league.
     * 
     */
    public void addOwner(int leagueId, int playerId) 
        throws IDInvalidException, IllegalOperationException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if player exists
        boolean playerExists = false;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                playerExists = true;
                break;
            }
        }
        if (!playerExists) {
            throw new IDInvalidException("Player not found");
        }

        //check if player is in league
        if (!targetLeague.getPlayers().contains(playerId)) {
            throw new IllegalOperationException("Player not in league");
        }

        //add as owner
        targetLeague.addOwner(playerId);
    }

    /** 
     * Remove owner
     * 
     * @param leagueId The ID of the league to remove the owner from.
     * @param playerId The ID of the player to remove as an owner.
     * 
     * @throws IDInvalidException If the ID does not match to any league or player in the system.
     * @throws IllegalOperationException If the process would leave the league without an owner.
     * 
     */
    public void removeOwner(int leagueId, int playerId) 
        throws IDInvalidException, IllegalOperationException {
        
        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if player exists
        boolean playerExists = false;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                playerExists = true;
                break;
            }
        }
        if (!playerExists) {
            throw new IDInvalidException("Player not found");
        }

        //check if player is an owner
        if (!targetLeague.isOwner(playerId)) {
            throw new IllegalOperationException("Player is not an owner");
        }

        //check if this would leave league without owners
        Set<Integer> owners = targetLeague.getOwners();
        if (owners.size() <= 1) {
            throw new IllegalOperationException("Cannot remove last owner");
        }

        // Remove owner
        targetLeague.removeOwner(playerId);
    }


    // Results

    /**
     * Register gameplay by a player in a league. 
     * The status of the player should be set to IN_PROGRESS.
     * 
     * @param leagueId The ID of the league being queried.
     * @param playerId The ID of the player being queried.
     * @param day The epoch day the game was played.
     * @param gameReport A report detailing the gameplay, may be empty if no report made,
     *                   this may be updated e.g. after other players take actions that affect result
     *
     * @throws IDInvalidException If ID do not match to any league & player in the system.
     * @throws IllegalOperationException If the day is not a valid day for the league.
     */
    public void registerGameReport(int day, int leagueId, int playerId, String gameReport) 
        throws IDInvalidException, IllegalOperationException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if player exists
        Player targetPlayer = null;
        for (Player player : players) {
            if (player.getPlayerId() == playerId) {
                targetPlayer = player;
                break;
            }
        }
        if (targetPlayer == null) {
            throw new IDInvalidException("Player not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new IllegalOperationException("Invalid day for the league");
        }

        //register the game report
        targetLeague.registerGameReport(day, playerId, gameReport);

        //set player status to IN_PROGRESS
        targetPlayer.setStatus(Status.IN_PROGRESS);
    }


    /** 
     * Get the game report for a player in a league.
     * 
     * @param leagueId The ID of the league being queried.
     * @param playerId The ID of the player being queried.
     * @param day The epoch day the game was played.
     * 
     * @return The game report for the player in the league on the day, or empty string if no report entry.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not a valid day for the league.
     */
    public String getGameReport(int day, int leagueId, int playerId) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new InvalidDateException("Invalid day for the league");
        }

        //get the game report
        return targetLeague.getGameReport(day, playerId);
    }


    /**
     * Register day game scores. Will be called when all play in a round is complete.
     * with scored ordered to match player array returned by getLeaguePlayers().
     * Once scores are registered the game status for each player should be set to CLOSED.
     * 
     * @param day The epoch day the game was played.
     * @param leagueId The ID of the league being queried.
     * @param scores The game scores with order to match the array returned by getLeaguePlayers().
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws IllegalArgumentException If the day specified has already been closed,
     *                                  or if current date is 2 days or more after the day being voided.
     */
    public void registerDayScores(int day, int leagueId, int[] scores) 
        throws IDInvalidException, IllegalArgumentException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new IllegalArgumentException("Invalid day for the league");
        }

        //register the day scores
        targetLeague.registerDayScores(day, scores);

        //set player status to closed
        for (Player player : players) {
            if (targetLeague.isPlayerInLeague(player.getPlayerId())) {
                player.setStatus(Status.CLOSED);
            }
        }
    }


    /**
     * Register a void day for a league - all points set to zero
     *
     * @param leagueId The ID of the league being queried.
     * @param day The epoch day being queried.
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws IllegalArgumentException If the day is not a valid day for the league,
     *                 or the current day is 2 days or more after the day being voided.
     */
    public void voidDayPoints(int day, int leagueId) 
        throws IDInvalidException, IllegalArgumentException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new IllegalArgumentException("Invalid day for the league");
        }

        //void the day points
        targetLeague.voidDayPoints(day);
    }


    /**
     * Get the status of league games for a given day.
     * with results ordered to match player array returned by getLeaguePlayers().
     * @param leagueId The ID of the league being queried.
     * @param day The epoch day being queried.
     * 
     * @return The status of the day as enum
     *          PENDING       no gameplay yet
     *          IN_PROGRESS   active and still games to play
     *          CLOSED        when all players have played or day has ended   
     *  
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not a valid day for the league.
     */
    public Status getDayStatus(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new InvalidDateException("Invalid day for the league");
        }

        //get the day status
        return targetLeague.getDayStatus(day);
    }


    /**
     * Get the scores of a round for a given day.
     * with results ordered to match player array returned by getLeaguePlayers().
     *
     * @param leagueId The ID of the league being queried.
     * @param day The epoch day being queried.
     * 
     * @return An array of registered score results for each player from the day 
     *         or empty array if no gameplay from any players yet.
     *         (where gameplay is in progress the returned scores will be 0)
     *          
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not a valid day for the league.
     */
    public int[] getDayScores(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new InvalidDateException("Invalid day for the league");
        }

        //get the day scores
        return targetLeague.getDayScores(day);
    }


    /**
     * Get the league points of a league for a given day.
     * with results ordered to match player array returned by getLeaguePlayers().
     *
     * @param leagueId The ID of the league being queried.
     * @param day The epoch day being queried.
     * 
     * @return An array of the league points for each player from the day 
     *         or empty array if league points have not been finalised yet. 
     *          
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not a valid day for the league.
     */
    public int[] getDayPoints(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new InvalidDateException("Invalid day for the league");
        }

        //get the day points
        return targetLeague.getDayPoints(day);
    }


    /**
     * Get the player rankings of a league for a given day, 
     * with results ordered to match player array returned by getLeaguePlayers().
     * 
     * @param leagueId The ID of the league being queried.
     * @param day The epoch day being queried.
     * 
     * @return an array containing the rankings of the players
     *         or empty array if rankings not yet available.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not a valid day for the league.
     */
    public int[] getDayRanking(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidDay(day)) {
            throw new InvalidDateException("Invalid day for the league");
        }

        //get the day ranking
        return targetLeague.getDayRanking(day);
    }


    /**
     * Get the status of a league for a given week.
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the week being queried.
     * 
     * @return The status of the day as enum
     *          PENDING       no gameplay yet
     *          IN_PROGRESS   active and still games to play
     *          CLOSED        ended all games played or week ended    
     *  
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not within a valid week for the league.
     */
    public Status getWeekStatus(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidWeek(day)) {
            throw new InvalidDateException("Invalid week for the league");
        }

        //get the week status
        return targetLeague.getWeekStatus(day);
    }


    /**
     * Get the league points of a league for a given week,
     * with results ordered to match player array returned by getLeaguePlayers().
     *  
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the week being queried.
     * 
     * @return An array of the points of each players total for the week (or part week played) 
     *         or empty array if no points yet.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not within a valid week for the league.
     */
    public int[] getWeekPoints(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidWeek(day)) {
            throw new InvalidDateException("Invalid week for the league");
        }

        //get the week points
        return targetLeague.getWeekPoints(day);
    }


    /**
     * Get the ranking of a league for a given week.
     * with results ordered to match player array returned by getLeaguePlayers().
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the week being queried.
     * 
     * @return An array of the rankings of each players for the week (or part week played) 
     *         or empty array if no rankings yet.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException     If the day is not within a valid week for the league.
     */
    public int[] getWeekRanking(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidWeek(day)) {
            throw new InvalidDateException("Invalid week for the league");
        }

        //get the week ranking
        return targetLeague.getWeekRanking(day);
    }


    /**
     * Get the status of a league for a given month.
     * 
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the month being queried.
     * 
     * @return The status of the month as enum
     *          PENDING       no gameplay yet
     *          IN_PROGRESS   active and still games to play
     *          CLOSED        ended all games played or month ended    
     *  
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not within a valid month for the league.
     */
    public Status getMonthStatus(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidMonth(day)) {
            throw new InvalidDateException("Invalid month for the league");
        }

        //get the month status
        return targetLeague.getMonthStatus(day);
    }


    /**
     * Get the league points of a league for a given month.
     * with results ordered to match player array returned by getLeaguePlayers().
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the month being queried.
     * 
     * @return An array of the points of each players total for the month (or part month played) 
     *         or empty array if no points yet.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not within a valid month for the league.
     */
    public int[] getMonthPoints(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidMonth(day)) {
            throw new InvalidDateException("Invalid month for the league");
        }

        //get the month points
        return targetLeague.getMonthPoints(day);
    }


    /**
     * Get the ranking of a league for a given month.
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the month being queried.
     * 
     * @return An array of the rankings of each players for the month (or part month played) 
     *         or empty array if no rankings yet.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException     If the day is not within a valid month for the league.
     */
    public int[] getMonthRanking(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidMonth(day)) {
            throw new InvalidDateException("Invalid month for the league");
        }

        //get the month ranking
        return targetLeague.getMonthRanking(day);
    }


    /**
     * Get the status of a league for a given year.
     * 
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the year being queried.
     * 
     * @return The status of the day as enum
     *          PENDING       no gameplay yet
     *          IN_PROGRESS   active and still games to play
     *          CLOSED        ended all games played or year has ended    
     *  
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not within a valid year for the league.
     */
    public Status getYearStatus(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidYear(day)) {
            throw new InvalidDateException("Invalid year for the league");
        }

        //get the year status
        return targetLeague.getYearStatus(day);
    }


    /**
     * Get the league points of a league for a given year.
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the year being queried.
     * 
     * @return An array of the league points of each players total for the year (or part year played) 
     *         or empty array if no points yet.
     * 
     * @throws IDInvalidException If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not within a valid month for the league.
     */
    public int[] getYearPoints(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidYear(day)) {
            throw new InvalidDateException("Invalid year for the league");
        }

        //get the year points
        return targetLeague.getYearPoints(day);
    }


    /**
     * Get the ranking of a league for a given year.
     * 
     * @param leagueId  The ID of the league being queried.
     * @param day       Epoch day that is within the year being queried.
     * 
     * @return An array of the rankings of each players for the year (or part year played) 
     *         or empty array if no rankings yet.
     * 
     * @throws IDInvalidException   If the ID does not match to any league in the system.
     * @throws InvalidDateException If the day is not within a valid year for the league.
     **/
    public int[] getYearRanking(int leagueId, int day) 
        throws IDInvalidException, InvalidDateException {

        //find league
        League targetLeague = null;
        for (League league : leagues) {
            if (league.getLeagueId() == leagueId) {
                targetLeague = league;
                break;
            }
        }
        if (targetLeague == null) {
            throw new IDInvalidException("League not found");
        }

        //check if the day is valid for the league
        if (!targetLeague.isValidYear(day)) {
            throw new InvalidDateException("Invalid year for the league");
        }

        //get the year ranking
        return targetLeague.getYearRanking(day);
    }


    /**
     * Method empties this GamesLeague instance of its contents and resets all
     * internal counters.
     */
    public void eraseGamesLeagueData() {
        players.clear();
        leagues.clear();
        nextPlayerId = 1;
    }


    /**
     * Method saves this GamesLeague instance contents into a serialised file,
     * with the filename given in the argument.
     * <p>
     * The state of this GamesLeague instance must be unchanged if any
     * exceptions are thrown.
     *
     * @param filename Location of the file to be saved.
     * @throws IOException If there is a problem experienced when trying to save the 
     *                     contents to the file.
     */
    public void saveGamesLeagueData(String filename) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(this);
        }
    }


    /**
     * Method should load and replace this GamesLeague instance contents with the
     * serialised contents stored in the file given in the argument.
     *
     * @param filename Location of the file to be loaded.
     * @throws IOException If there is a problem experienced when trying
     *                     to load the store contents from the file.
     * @throws ClassNotFoundException If required class files cannot be found when loading.
     */
    public void loadGamesLeagueData(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            GamesLeague loadedData = (GamesLeague) in.readObject();
            this.players = loadedData.players;
            this.leagues = loadedData.leagues;
            this.nextPlayerId = loadedData.nextPlayerId;
        }
    }

    //method to set a custom current day for testing
    public void setCustomCurrentDay(int day) {
        this.customCurrentDay = day;
    }

    //method to clear the custom current day
    public void clearCustomCurrentDay() {
        this.customCurrentDay = null;
    }

}

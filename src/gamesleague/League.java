package gamesleague;

import java.util.*;
import java.time.LocalDate;

//represents a league in the games system where players can compete
public class League {
    //unique identifier for the league
    private int leagueId;
    //name of the league
    private String name;
    //id of the player who created the league
    private int ownerId;
    //type of game played in this league
    private String gameType;
    //list of player ids who are members of the league
    private List<Integer> players;
    //maps player ids to their daily scores
    private Map<Integer, List<Integer>> dailyScores;
    //maps player ids to their total league points
    private Map<Integer, Integer> leaguePoints;
    //set of player ids who have been invited to join
    private Set<Integer> invitedPlayers;
    //set of email addresses that have been invited
    private Set<String> invitedEmails;
    //set of player ids who are currently active
    private Set<Integer> activePlayers;
    //set of player ids who are owners of the league
    private Set<Integer> owners;
    //epoch day when league starts
    private int startDate;
    //epoch day when league ends
    private int endDate;
    //maps day_playerId to game reports
    private Map<String, String> gameReports = new HashMap<>();
    //maps days to score arrays
    private Map<String, int[]> dayScores = new HashMap<>();
    //maps days to point arrays
    private Map<String, int[]> dayPoints = new HashMap<>();

    //creates a new league with the given details
    public League(int leagueId, String name, int ownerId, String gameType) {
        this.leagueId = leagueId;
        this.name = name;
        this.ownerId = ownerId;
        this.gameType = gameType;
        this.players = new ArrayList<>();
        this.dailyScores = new HashMap<>();
        this.leaguePoints = new HashMap<>();
        this.invitedPlayers = new HashSet<>();
        this.invitedEmails = new HashSet<>();
        this.activePlayers = new HashSet<>();
        this.owners = new HashSet<>();
        this.owners.add(ownerId); // Initial owner
        this.startDate = 0;
        this.endDate = 0;
    }

    //returns the league's unique identifier
    public int getLeagueId() {
        return leagueId;
    }

    //returns the league's name
    public String getName() {
        return name;
    }

    //updates the league's name
    public void setName(String name) {
        this.name = name;
    }

    //returns the id of the league creator
    public int getOwnerId() {
        return ownerId;
    }

    //returns the type of game played in this league
    public String getGameType() {
        return gameType;
    }

    //returns the list of player ids in the league
    public List<Integer> getPlayers() {
        return players;
    }

    //adds a new player to the league and initializes their scores
    public void addPlayer(int playerId) {
        if (!players.contains(playerId)) {
            players.add(playerId);
            dailyScores.put(playerId, new ArrayList<>());
            leaguePoints.put(playerId, 0);
            invitedPlayers.remove(playerId); // Remove from invited list once joined
            activePlayers.add(playerId); // New players are active by default
        }
    }

    //invites a player to join the league
    public void invitePlayer(int playerId) {
        if (!players.contains(playerId) && !invitedPlayers.contains(playerId)) {
            invitedPlayers.add(playerId);
        }
    }

    //adds a player as an owner of the league
    public void addOwner(int playerId) {
        owners.add(playerId);
    }

    //checks if a player is an owner of the league
    public boolean isOwner(int playerId) {
        return owners.contains(playerId);
    }

    //adds an email to the list of invited emails
    public void addInvite(String email) {
        invitedEmails.add(email);
    }

    //removes a player's invitation to join the league
    public void removeInvite(int playerId) {
        invitedPlayers.remove(playerId);
    }

    //removes an email from the list of invited emails
    public void removeInvite(String email) {
        invitedEmails.remove(email);
    }

    //checks if a player has been invited to join the league
    public boolean isPlayerInvited(int playerId) {
        return invitedPlayers.contains(playerId);
    }

    //returns the set of player ids who have been invited
    public Set<Integer> getInvitedPlayers() {
        return new HashSet<>(invitedPlayers);
    }

    //returns the list of email addresses that have been invited
    public List<String> getEmailInvites() {
        return new ArrayList<>(invitedEmails);
    }
    
    //checks if an email has been invited to join the league
    public boolean hasInvite(String email) {
        return invitedEmails.contains(email);
    }

    //records a player's score for the current day
    public void recordScore(int playerId, int score) {
        if (players.contains(playerId)) {
            dailyScores.get(playerId).add(score);
        }
    }

    //calculates and assigns league points based on the latest scores
    public void finalizeDailyScores() {
        Map<Integer, Integer> latestScores = new HashMap<>();
        for (int playerId : players) {
            List<Integer> scores = dailyScores.get(playerId);
            int lastScore = (scores.isEmpty()) ? 36 : scores.get(scores.size() - 1);
            latestScores.put(playerId, lastScore);
        }
        assignLeaguePoints(latestScores);
    }

    //assigns points to players based on their rankings
    private void assignLeaguePoints(Map<Integer, Integer> scores) {
        List<Map.Entry<Integer, Integer>> sortedScores = new ArrayList<>(scores.entrySet());
        sortedScores.sort(Comparator.comparingInt(Map.Entry::getValue));
        
        int prevScore = -1;
        int rank = 0;
        int points = 3;
        for (Map.Entry<Integer, Integer> entry : sortedScores) {
            if (entry.getValue() != prevScore) {
                rank++;
                points = (rank == 1) ? 3 : 1;
            }
            leaguePoints.put(entry.getKey(), leaguePoints.get(entry.getKey()) + points);
            prevScore = entry.getValue();
        }
    }

    //returns the total league points for each player
    public Map<Integer, Integer> getLeaguePoints() {
        return leaguePoints;
    }

    //returns the weekly rankings sorted by points
    public List<Map.Entry<Integer, Integer>> getWeeklyRanking() {
        List<Map.Entry<Integer, Integer>> rankings = new ArrayList<>(leaguePoints.entrySet());
        rankings.sort((a, b) -> b.getValue() - a.getValue());
        return rankings;
    }

    //sets the start date of the league
    public void setStartDate(int day) {
        this.startDate = day;
    }

    //returns the start date of the league
    public int getStartDate() {
        return startDate;
    }

    //sets the end date of the league
    public void setEndDate(int day) {
        this.endDate = day;
    }

    //returns the end date of the league
    public int getEndDate() {
        return endDate;
    }

    //resets all player scores and points to zero
    public void resetScores() {
        dailyScores.clear();
        leaguePoints.clear();
        for (int playerId : players) {
            dailyScores.put(playerId, new ArrayList<>());
            leaguePoints.put(playerId, 0);
        }
    }

    //checks if a player is currently active in the league
    public boolean isPlayerActive(int playerId) {
        return activePlayers.contains(playerId);
    }

    //marks a player as active in the league
    public void setPlayerActive(int playerId) {
        if (players.contains(playerId)) {
            activePlayers.add(playerId);
        }
    }

    //marks a player as inactive in the league
    public void setPlayerInactive(int playerId) {
        activePlayers.remove(playerId);
    }

    //returns the set of owner ids for the league
    public Set<Integer> getOwners() {
        return new HashSet<>(owners);
    }

    //removes an owner from the league
    public void removeOwner(int playerId) {
        owners.remove(playerId);
    }

    //checks if a given day is within the league's active period
    public boolean isValidDay(int day) {
        return startDate > 0 && day >= startDate && (endDate == 0 || day <= endDate);
    }

    //checks if a given week falls within the league's active period
    public boolean isValidWeek(int day) {
        if (!isValidDay(day)) {
            return false;
        }
        
        int weekStart = day - (day % 7);
        int weekEnd = weekStart + 6;
        
        return weekStart <= endDate || (endDate == 0) && weekEnd >= startDate;
    }

    //checks if a given month falls within the league's active period
    public boolean isValidMonth(int day) {
        if (!isValidDay(day)) {
            return false;
        }
        
        LocalDate date = LocalDate.ofEpochDay(day);
        LocalDate firstDayOfMonth = date.withDayOfMonth(1);
        LocalDate lastDayOfMonth = date.withDayOfMonth(date.lengthOfMonth());
        
        int monthStart = (int)firstDayOfMonth.toEpochDay();
        int monthEnd = (int)lastDayOfMonth.toEpochDay();
        
        return monthStart <= endDate || (endDate == 0) && monthEnd >= startDate;
    }

    //checks if a given year falls within the league's active period
    public boolean isValidYear(int day) {
        if (!isValidDay(day)) {
            return false;
        }
        
        int yearStart = day - (day % 365);
        int yearEnd = yearStart + 364;
        
        return yearStart <= endDate || (endDate == 0) && yearEnd >= startDate;
    }

    //stores a game report for a specific player and day
    public void registerGameReport(int day, int playerId, String gameReport) {
        String key = day + "_" + playerId;
        gameReports.put(key, gameReport);
    }

    //retrieves a game report for a specific player and day
    public String getGameReport(int day, int playerId) {
        String key = day + "_" + playerId;
        return gameReports.getOrDefault(key, "");
    }

    //stores the scores for all players for a specific day
    public void registerDayScores(int day, int[] scores) {
        dayScores.put(String.valueOf(day), scores.clone());
    }

    //retrieves the scores for all players for a specific day
    public int[] getDayScores(int day) {
        return dayScores.getOrDefault(String.valueOf(day), new int[0]);
    }

    //checks if a player is a member of the league
    public boolean isPlayerInLeague(int playerId) {
        return players.contains(playerId);
    }

    //sets all scores for a specific day to zero
    public void voidDayPoints(int day) {
        int[] zeroScores = new int[players.size()];
        dayScores.put(String.valueOf(day), zeroScores);
    }

    //returns the status of a specific day in the league
    public Status getDayStatus(int day) {
        if (!isValidDay(day)) {
            return Status.PENDING;
        }
        
        int[] scores = getDayScores(day);
        if (scores.length == 0) {
            return Status.PENDING;
        }
        
        if (scores.length == players.size()) {
            return Status.CLOSED;
        }
        
        return Status.IN_PROGRESS;
    }

    //calculates and returns the points earned by players for a specific day
    public int[] getDayPoints(int day) {
        if (dayPoints.containsKey(String.valueOf(day))) {
            return dayPoints.get(String.valueOf(day));
        }

        int[] scores = getDayScores(day);
        if (scores.length == 0) {
            return new int[0];
        }

        int[] points = new int[players.size()];
        boolean isDiceRoll = gameType.equals("DICEROLL");
        

        int bestScore = isDiceRoll ? Integer.MAX_VALUE : Integer.MIN_VALUE;
        int bestScoreIndex = -1;
        
        for (int i = 0; i < scores.length; i++) {
            if (isDiceRoll) {
                if (scores[i] < bestScore) {
                    bestScore = scores[i];
                    bestScoreIndex = i;
                }
            } else {
                if (scores[i] > bestScore) {
                    bestScore = scores[i];
                    bestScoreIndex = i;
                }
            }
        }
        
        for (int i = 0; i < scores.length; i++) {
            points[i] = (i == bestScoreIndex) ? 3 : 1;
        }

        dayPoints.put(String.valueOf(day), points);
        return points;
    }

    //calculates and returns the rankings for a specific day
    public int[] getDayRanking(int day) {
        int[] scores = getDayScores(day);
        if (scores.length == 0) return new int[0];
        
        int[] rankings = new int[scores.length];
        boolean isDiceRoll = gameType.equals("DICEROLL");
        
        for (int i = 0; i < scores.length; i++) {
            int rank = 1;
            for (int j = 0; j < scores.length; j++) {
                if (i != j) { // Don't compare with self
                    if (isDiceRoll) {
                        // Higher score is better in DiceRoll
                        if (scores[j] > scores[i]) rank++;
                    } else {
                        // Lower score is better in WordMaster
                        if (scores[j] < scores[i]) rank++;
                    }
                }
            }
            rankings[i] = rank;
        }
        return rankings;
    }

    //returns the status of a specific week in the league
    public Status getWeekStatus(int day) {
        if (!isValidWeek(day)) {
            return Status.PENDING;
        }
        
        int weekStart = day - (day % 7);
        int weekEnd = weekStart + 6;
        
        boolean hasAnyScores = false;
        boolean allDaysClosed = true;
        
        for (int d = weekStart; d <= weekEnd; d++) {
            Status dayStatus = getDayStatus(d);
            if (dayStatus != Status.PENDING) hasAnyScores = true;
            if (dayStatus != Status.CLOSED) allDaysClosed = false;
        }
        
        if (!hasAnyScores) return Status.PENDING;
        if (allDaysClosed) return Status.CLOSED;
        return Status.IN_PROGRESS;
    }

    //calculates and returns the total points earned by players for a specific week
    public int[] getWeekPoints(int day) {
        int weekStart = day - (day % 7);
        int weekEnd = weekStart + 6;
        
        int[] weekPoints = new int[players.size()];
        for (int d = weekStart; d <= weekEnd; d++) {
            int[] dayPoints = getDayPoints(d);
            if (dayPoints.length > 0) {
                for (int i = 0; i < dayPoints.length; i++) {
                    weekPoints[i] += dayPoints[i];
                }
            }
        }
        return weekPoints;
    }

    //calculates and returns the rankings for a specific week
    public int[] getWeekRanking(int day) {
        int[] points = getWeekPoints(day);
        if (points.length == 0) return new int[0];
        
        int[] rankings = new int[points.length];
        boolean isDiceRoll = gameType.equals("DICEROLL");
        
        for (int i = 0; i < points.length; i++) {
            int rank = 1;
            for (int j = 0; j < points.length; j++) {
                if (i != j) { // Don't compare with self
                    if (isDiceRoll) {
                        // Higher score is better in DiceRoll
                        if (points[j] > points[i]) rank++;
                    } else {
                        // Lower score is better in WordMaster
                        if (points[j] < points[i]) rank++;
                    }
                }
            }
            rankings[i] = rank;
        }
        return rankings;
    }

    //returns the status of a specific month in the league
    public Status getMonthStatus(int day) {
        if (!isValidMonth(day)) {
            return Status.PENDING;
        }
        
        LocalDate date = LocalDate.ofEpochDay(day);
        LocalDate firstDayOfMonth = date.withDayOfMonth(1);
        LocalDate lastDayOfMonth = date.withDayOfMonth(date.lengthOfMonth());
        
        int monthStart = (int)firstDayOfMonth.toEpochDay();
        int monthEnd = (int)lastDayOfMonth.toEpochDay();
        
        boolean hasAnyScores = false;
        boolean allDaysClosed = true;
        
        for (int d = monthStart; d <= monthEnd; d++) {
            Status dayStatus = getDayStatus(d);
            if (dayStatus != Status.PENDING) hasAnyScores = true;
            if (dayStatus != Status.CLOSED) allDaysClosed = false;
        }
        
        if (!hasAnyScores) return Status.PENDING;
        if (allDaysClosed) return Status.CLOSED;
        return Status.IN_PROGRESS;
    }

    //calculates and returns the total points earned by players for a specific month
    public int[] getMonthPoints(int day) {
        LocalDate date = LocalDate.ofEpochDay(day);
        LocalDate firstDayOfMonth = date.withDayOfMonth(1);
        LocalDate lastDayOfMonth = date.withDayOfMonth(date.lengthOfMonth());
        
        int monthStart = (int)firstDayOfMonth.toEpochDay();
        int monthEnd = (int)lastDayOfMonth.toEpochDay();
        
        int[] monthPoints = new int[players.size()];
        for (int d = monthStart; d <= monthEnd; d++) {
            int[] dayPoints = getDayPoints(d);
            if (dayPoints.length > 0) {
                for (int i = 0; i < dayPoints.length; i++) {
                    monthPoints[i] += dayPoints[i];
                }
            }
        }
        return monthPoints;
    }

    //calculates and returns the rankings for a specific month
    public int[] getMonthRanking(int day) {
        int[] points = getMonthPoints(day);
        if (points.length == 0) return new int[0];
        
        int[] rankings = new int[points.length];
        boolean isDiceRoll = gameType.equals("DICEROLL");
        

        for (int i = 0; i < points.length; i++) {
            int rank = 1;
            for (int j = 0; j < points.length; j++) {
                if (i != j) { 
                    if (isDiceRoll) {
                        //higher score is better in DiceRoll
                        if (points[j] > points[i]) rank++;
                    } else {
                        //lower score is better in WordMaster
                        if (points[j] < points[i]) rank++;
                    }
                }
            }
            rankings[i] = rank;
        }
        return rankings;
    }

    //returns the status of a specific year in the league
    public Status getYearStatus(int day) {
        if (!isValidYear(day)) {
            return Status.PENDING;
        }
        
        int yearStart = day - (day % 365);
        int yearEnd = yearStart + 364;
        
        boolean hasAnyScores = false;
        boolean allDaysClosed = true;
        
        for (int d = yearStart; d <= yearEnd; d++) {
            Status dayStatus = getDayStatus(d);
            if (dayStatus != Status.PENDING) hasAnyScores = true;
            if (dayStatus != Status.CLOSED) allDaysClosed = false;
        }
        
        if (!hasAnyScores) return Status.PENDING;
        if (allDaysClosed) return Status.CLOSED;
        return Status.IN_PROGRESS;
    }

    //calculates and returns the total points earned by players for a specific year
    public int[] getYearPoints(int day) {
        int yearStart = day - (day % 365);
        int yearEnd = yearStart + 364;
        
        int[] yearPoints = new int[players.size()];
        for (int d = yearStart; d <= yearEnd; d++) {
            int[] dayPoints = getDayPoints(d);
            if (dayPoints.length > 0) {
                for (int i = 0; i < dayPoints.length; i++) {
                    yearPoints[i] += dayPoints[i];
                }
            }
        }
        return yearPoints;
    }

    //calculates and returns the rankings for a specific year
    public int[] getYearRanking(int day) {
        int[] points = getYearPoints(day);
        if (points.length == 0) return new int[0];
        
        int[] rankings = new int[points.length];
        boolean isDiceRoll = gameType.equals("DICEROLL");
        
        for (int i = 0; i < points.length; i++) {
            int rank = 1;
            for (int j = 0; j < points.length; j++) {
                if (i != j) { // Don't compare with self
                    if (isDiceRoll) {
                        // Higher score is better in DiceRoll
                        if (points[j] > points[i]) rank++;
                    } else {
                        // Lower score is better in WordMaster
                        if (points[j] < points[i]) rank++;
                    }
                }
            }
            rankings[i] = rank;
        }
        return rankings;
    }
}
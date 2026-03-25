package gamesleague;

import java.time.LocalDate;

//represents a player in the games league system
public class Player {
    //unique identifier for the player
    private int playerId;
    //email address of the player
    private String email;
    //display name shown to other players
    private String displayName;
    //full name of the player
    private String name;
    //contact phone number
    private String phone;
    //date when player joined the system
    private LocalDate joinDate;
    //whether the player account has been deactivated
    private boolean isDeactivated;
    //current status of the player
    private Status status = Status.PENDING;

    //creates a new player with the given details
    public Player(int playerId, String email, String displayName, String name, String phone) {
        this.playerId = playerId;
        this.email = email;
        this.displayName = displayName;
        this.name = name;
        this.phone = phone;
        this.joinDate = DateProvider.now();
        this.isDeactivated = false;
    }

    //returns the player's unique identifier
    public int getPlayerId() {
        return playerId;
    }

    //returns the player's email address
    public String getEmail() {
        return email;
    }

    //returns the player's display name
    public String getDisplayName() {
        return displayName;
    }

    //updates the player's display name
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    //updates the player's email
    public void setEmail(String email) {
        this.email = email;
    }

    //updates the player's phone number
    public void setPhone(String phone) {
        this.phone = phone;
    }

    //updates the player's join date
    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    //returns the date when the player joined
    public LocalDate getJoinDate() {
        return joinDate;
    }

    //checks if the player account is deactivated
    public boolean isDeactivated() {
        return isDeactivated;
    }

    //deactivates the player account
    public void deactivate() {
        this.isDeactivated = true;
    }

    //updates the player's current status
    public void setStatus(Status status) {
        this.status = status;
    }

    //returns the player's current status
    public Status getStatus() {
        return status;
    }
}

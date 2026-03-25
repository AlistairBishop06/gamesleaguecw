package gamesleague;

//represents the current status of a league or game
public enum Status {
    //no gameplay has occurred yet
    PENDING, 
    //gameplay is currently active
    IN_PROGRESS, 
    //gameplay has ended
    CLOSED;
}
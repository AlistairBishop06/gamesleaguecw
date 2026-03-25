package gamesleague;

//exception thrown when attempting to use a name that already exists in the system
public class IllegalNameException extends RuntimeException {
    public IllegalNameException(String m) {
        super(m);
    }
}

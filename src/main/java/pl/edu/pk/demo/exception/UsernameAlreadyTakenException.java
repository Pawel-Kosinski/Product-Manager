package pl.edu.pk.demo.exception;

public class UsernameAlreadyTakenException extends RuntimeException {
    public UsernameAlreadyTakenException(String username) {
        super("Nazwa użytkownika '" + username + "' jest już zajęta");
    }
}

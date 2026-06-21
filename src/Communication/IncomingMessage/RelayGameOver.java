package Communication.IncomingMessage;

public class RelayGameOver {
    public final String reason;
    public final String winner;

    public RelayGameOver(String reason, String winner) {
        this.reason = reason;
        this.winner = winner;
    }
}

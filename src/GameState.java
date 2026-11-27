
public class GameState {

    int winningScore = 5;

    // Ball position
    int ballX = 440;
    int ballY = 240;

    // Ball speed
    int ballSpeedX = 4;
    int ballSpeedY = 3;

    // Paddle positions
    int player1Y = 200;
    int player2Y = 200;

    // Scores
    int player1Score = 0;
    int player2Score = 0;

    // Match status
    boolean gameOver = false;
    String winner = "";

    public synchronized void resetGame() {

        ballX = 440;
        ballY = 240;

        ballSpeedX = 4;
        ballSpeedY = 3;

        player1Y = 200;
        player2Y = 200;

        player1Score = 0;
        player2Score = 0;

        gameOver = false;
        winner = "";
    }
}

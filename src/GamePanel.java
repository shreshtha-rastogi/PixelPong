
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends Panel {

    GameState state;
    GameWindow gameWindow;

    boolean isServer;

    GameServer server;
    GameClient client;

    volatile boolean upPressed = false;
    volatile boolean downPressed = false;
    volatile boolean wPressed = false;
    volatile boolean sPressed = false;

    int paddleSpeed = 6;

    volatile boolean running = true;

    Thread gameThread;

    boolean winnerShown = false;

    public GamePanel(GameState state, GameWindow gameWindow,
                     boolean isServer, GameServer server,
                     GameClient client) {

        this.state = state;
        this.gameWindow = gameWindow;
        this.isServer = isServer;
        this.server = server;
        this.client = client;

        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyListener() {

            public void keyPressed(KeyEvent e) {

                int key = e.getKeyCode();

                if (key == KeyEvent.VK_W) wPressed = true;
                if (key == KeyEvent.VK_S) sPressed = true;

                if (!isServer) {
                    if (key == KeyEvent.VK_UP) upPressed = true;
                    if (key == KeyEvent.VK_DOWN) downPressed = true;
                }
            }

            public void keyReleased(KeyEvent e) {

                int key = e.getKeyCode();

                if (key == KeyEvent.VK_W) wPressed = false;
                if (key == KeyEvent.VK_S) sPressed = false;

                if (!isServer) {
                    if (key == KeyEvent.VK_UP) upPressed = false;
                    if (key == KeyEvent.VK_DOWN) downPressed = false;
                }
            }

            public void keyTyped(KeyEvent e) {}
        });

        startGame();
    }

    public void setServer(GameServer server) {
        this.server = server;
    }

    public void setClient(GameClient client) {
        this.client = client;
    }

    public void updateGameScore() {
        gameWindow.updateScore();
    }

    public void showWinner() {

        if (!winnerShown && state.gameOver) {

            winnerShown = true;

            gameWindow.showWinner(state.winner);
        }
    }

    public void startGame() {

        if (gameThread != null && gameThread.isAlive()) {
            return;
        }

        running = true;

        gameThread = new Thread(new Runnable() {

            public void run() {

                while (running) {

                    // CLIENT SIDE
                    if (!isServer) {

                        if (upPressed) {
                            state.player2Y -= paddleSpeed;
                        }

                        if (downPressed) {
                            state.player2Y += paddleSpeed;
                        }

                        if (state.player2Y < 0) {
                            state.player2Y = 0;
                        }

                        if (state.player2Y > getHeight() - 100) {
                            state.player2Y = getHeight() - 100;
                        }

                        if (client != null) {
                            client.sendPlayerMovement(state.player2Y);
                        }

                        repaint();

                        try {
                            Thread.sleep(16);
                        }
                        catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }

                        continue;
                    }

                    // SERVER SIDE
                    if (state.gameOver) {
                        repaint();

                        try {
                            Thread.sleep(16);
                        }
                        catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }

                        continue;
                    }

                    int width = getWidth();
                    int height = getHeight();

                    if (width <= 0 || height <= 0) {
                        continue;
                    }

                    synchronized (state) {

                        // Move ball
                        state.ballX += state.ballSpeedX;
                        state.ballY += state.ballSpeedY;

                        // Top and bottom collision
                        if (state.ballY <= 0 ||
                            state.ballY >= height - 20) {

                            state.ballSpeedY *= -1;
                        }

                        // Player 1 paddle movement
                        if (wPressed) {
                            state.player1Y -= paddleSpeed;
                        }

                        if (sPressed) {
                            state.player1Y += paddleSpeed;
                        }

                        if (state.player1Y < 0) {
                            state.player1Y = 0;
                        }

                        if (state.player1Y > height - 100) {
                            state.player1Y = height - 100;
                        }

                        // Player 1 collision
                        if (state.ballX <= 42 &&
                            state.ballY + 20 >= state.player1Y &&
                            state.ballY <= state.player1Y + 100 &&
                            state.ballSpeedX < 0) {

                            state.ballSpeedX *= -1;
                        }

                        // Player 2 collision
                        if (state.ballX + 20 >= width - 42 &&
                            state.ballY + 20 >= state.player2Y &&
                            state.ballY <= state.player2Y + 100 &&
                            state.ballSpeedX > 0) {

                            state.ballSpeedX *= -1;
                        }

                        // Player 2 scores
                        if (state.ballX < 0) {

                            state.player2Score++;

                            state.ballX = width / 2;
                            state.ballY = height / 2;

                            state.ballSpeedX = 4;
                            state.ballSpeedY = 3;
                        }

                        // Player 1 scores
                        if (state.ballX > width) {

                            state.player1Score++;

                            state.ballX = width / 2;
                            state.ballY = height / 2;

                            state.ballSpeedX = -4;
                            state.ballSpeedY = 3;
                        }

                        // Check winner
                        if (state.player1Score >= state.winningScore) {

                            state.gameOver = true;
                            state.winner = "PLAYER 1";
                        }

                        if (state.player2Score >= state.winningScore) {

                            state.gameOver = true;
                            state.winner = "PLAYER 2";
                        }
                    }

                    updateGameScore();

                    if (state.gameOver) {
                        showWinner();
                    }

                    repaint();

                    try {
                        Thread.sleep(16);
                    }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        });

        gameThread.start();
    }

    public void stopGame() {
        running = false;

        if (gameThread != null) {
            gameThread.interrupt();
        }
    }

    public void restartGame() {

        stopGame();

        try {
            if (gameThread != null) {
                gameThread.join();
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        winnerShown = false;

        startGame();
    }

    @Override
    public void paint(Graphics g) {

        int width = getWidth();
        int height = getHeight();

        g.setColor(Color.WHITE);

        // Center line
        for (int i = 0; i < height; i += 30) {
            g.fillRect(width / 2 - 2, i, 4, 15);
        }

        // Player 1 paddle
        g.fillRect(30, state.player1Y, 12, 100);

        // Player 2 paddle
        g.fillRect(width - 42, state.player2Y, 12, 100);

        // Ball
        g.setColor(Color.YELLOW);
        g.fillOval(state.ballX, state.ballY, 20, 20);
    }
}

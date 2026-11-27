
import java.awt.*;
import java.awt.event.*;

public class GameWindow extends Frame {

    GameState state;

    Button rematchButton;

    Label player1;
    Label player2;
    Label timerLabel;

    GamePanel gameArea;

    Label winnerLabel;

    int seconds = 0;

    Thread timerThread;

    volatile boolean timerRunning = false;

    GameServer server;
    GameClient client;

    boolean isServer;

    public GameWindow(GameState state, boolean isServer) {

        this.state = state;
        this.isServer = isServer;

        setTitle("Pixel Pong");
        setSize(900, 600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setResizable(false);

        // Score labels
        player1 = new Label("Player 1: 0", Label.CENTER);
        player2 = new Label("Player 2: 0", Label.CENTER);

        timerLabel = new Label("Time: 00:00", Label.CENTER);

        Panel scorePanel = new Panel(new GridLayout(1, 3));

        scorePanel.add(player1);
        scorePanel.add(timerLabel);
        scorePanel.add(player2);

        // Rematch button
        rematchButton = new Button("REMATCH");

        // Game area
        gameArea = new GamePanel(
            state, this, isServer, null, null
        );

        add(scorePanel, BorderLayout.NORTH);
        add(gameArea, BorderLayout.CENTER);
        add(rematchButton, BorderLayout.SOUTH);

        // Rematch
        rematchButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                rematchGame();
            }
        });

        // Window closing
        addWindowListener(new WindowAdapter() {

            public void windowClosing(WindowEvent e) {

                stopTimer();

                gameArea.stopGame();

                if (server != null) {
                    server.closeServer();
                }

                if (client != null) {
                    client.closeConnection();
                }

                dispose();
            }
        });

        setVisible(true);

        gameArea.requestFocus();

        // Start server or client
        if (isServer) {
            startServer();
        }

        startTimer();
    }

    // Start server
    public void startServer() {

        Thread serverThread = new Thread(new Runnable() {

            public void run() {

                server = new GameServer(state);

                gameArea.setServer(server);

                System.out.println("Server Ready!");

            }
        });

        serverThread.start();
    }

    // Connect client
    public void startClient(String ipAddress) {

        Thread clientThread = new Thread(new Runnable() {

            public void run() {

                client = new GameClient(
                    ipAddress, state, gameArea
                );

                gameArea.setClient(client);

                if (client.connected) {
                    client.receiveGameState();
                }

            }
        });

        clientThread.start();
    }

    // Update scores
    public void updateScore() {

        player1.setText(
            "Player 1: " + state.player1Score
        );

        player2.setText(
            "Player 2: " + state.player2Score
        );
    }

    // Start timer
    public void startTimer() {

        if (timerThread != null && timerThread.isAlive()) {
            return;
        }

        timerRunning = true;

        timerThread = new Thread(new Runnable() {

            public void run() {

                while (timerRunning) {

                    try {
                        Thread.sleep(1000);
                    }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }

                    if (timerRunning) {
                        seconds++;
                        updateTimer();
                    }
                }
            }
        });

        timerThread.start();
    }

    // Update timer
    public void updateTimer() {

        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;

        timerLabel.setText(
            String.format(
                "Time: %02d:%02d",
                minutes,
                remainingSeconds
            )
        );
    }

    // Stop timer
    public void stopTimer() {

        timerRunning = false;

        if (timerThread != null) {
            timerThread.interrupt();
        }
    }

    // Display winner
    public void showWinner(String winner) {

        stopTimer();

        if (winnerLabel == null) {

            winnerLabel = new Label(
                winner + " WINS!",
                Label.CENTER
            );

            winnerLabel.setFont(
                new Font("Arial", Font.BOLD, 25)
            );

            add(winnerLabel, BorderLayout.SOUTH);

            remove(rematchButton);

            Panel bottomPanel = new Panel(new GridLayout(2, 1));

            bottomPanel.add(winnerLabel);
            bottomPanel.add(rematchButton);

            add(bottomPanel, BorderLayout.SOUTH);

            validate();
            repaint();
        }
    }

    // Rematch
    public void rematchGame() {

        if (!isServer) {
            return;
        }

        stopTimer();

        try {
            if (timerThread != null) {
                timerThread.join();
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        synchronized (state) {
            state.resetGame();
        }

        if (winnerLabel != null) {
            remove(winnerLabel);
            winnerLabel = null;
        }

        seconds = 0;

        timerLabel.setText("Time: 00:00");

        updateScore();

        validate();
        repaint();

        gameArea.restartGame();

        startTimer();

        gameArea.requestFocus();
    }
}

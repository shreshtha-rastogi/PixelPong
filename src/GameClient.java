
import java.net.*;
import java.io.*;

public class GameClient {

    Socket socket;

    DataInputStream input;
    DataOutputStream output;

    GameState state;
    GamePanel gamePanel;

    volatile boolean connected = false;

    public GameClient(String ipAddress, GameState state,
                      GamePanel gamePanel) {

        this.state = state;
        this.gamePanel = gamePanel;

        try {

            socket = new Socket(ipAddress, 5000);

            input = new DataInputStream(
                socket.getInputStream()
            );

            output = new DataOutputStream(
                socket.getOutputStream()
            );

            connected = true;

            System.out.println("Connected to Server!");

        }
        catch (IOException e) {

            System.out.println(
                "Connection Error: " + e.getMessage()
            );
        }
    }

    // Send Player 2 movement
    public void sendPlayerMovement(int playerY) {

        if (!connected) return;

        try {

            output.writeInt(playerY);
            output.flush();

        }
        catch (IOException e) {

            System.out.println("Unable to send movement!");
            closeConnection();
        }
    }

    // Receive game state from Server
    public void receiveGameState() {

        Thread receiveThread = new Thread(new Runnable() {

            public void run() {

                while (connected) {

                    try {

                        synchronized (state) {

                            state.ballX = input.readInt();
                            state.ballY = input.readInt();

                            state.player1Y = input.readInt();
                            state.player2Y = input.readInt();

                            state.player1Score = input.readInt();
                            state.player2Score = input.readInt();

                            state.gameOver = input.readBoolean();
                            state.winner = input.readUTF();
                        }

                        gamePanel.repaint();
                        gamePanel.updateGameScore();

                        if (state.gameOver) {
                            gamePanel.showWinner();
                        }

                    }
                    catch (IOException e) {

                        System.out.println("Server Disconnected!");

                        closeConnection();
                        break;
                    }
                }
            }
        });

        receiveThread.start();
    }

    // Close connection
    public void closeConnection() {

        connected = false;

        try {

            if (socket != null) {
                socket.close();
            }

            System.out.println("Client Disconnected!");

        }
        catch (IOException e) {

            System.out.println(e.getMessage());
        }
    }
}

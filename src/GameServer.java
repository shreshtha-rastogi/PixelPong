
import java.net.*;
import java.io.*;

public class GameServer {

    ServerSocket serverSocket;
    Socket socket;

    DataInputStream input;
    DataOutputStream output;

    GameState state;

    volatile boolean running = true;

    public GameServer(GameState state) {

        this.state = state;

        try {

            serverSocket = new ServerSocket(5000);

            System.out.println("Server Started!");
            System.out.println("Waiting for Player 2...");

            socket = serverSocket.accept();

            input = new DataInputStream(
                socket.getInputStream()
            );

            output = new DataOutputStream(
                socket.getOutputStream()
            );

            System.out.println("Player 2 Connected!");

            receivePlayerMovement();
            startSendingGameState();

        }
        catch (IOException e) {

            System.out.println(
                "Server Error: " + e.getMessage()
            );

            closeServer();
        }
    }

    // Receive Player 2 movement
    public void receivePlayerMovement() {

        Thread receiveThread = new Thread(new Runnable() {

            public void run() {

                while (running) {

                    try {

                        int player2Y = input.readInt();

                        synchronized (state) {
                            state.player2Y = player2Y;
                        }

                    }
                    catch (IOException e) {

                        System.out.println(
                            "Player 2 Disconnected!"
                        );

                        closeServer();
                        break;
                    }
                }
            }
        });

        receiveThread.start();
    }

    // Send complete game state
    public void sendGameState() {

        try {

            synchronized (state) {

                output.writeInt(state.ballX);
                output.writeInt(state.ballY);

                output.writeInt(state.player1Y);
                output.writeInt(state.player2Y);

                output.writeInt(state.player1Score);
                output.writeInt(state.player2Score);

                output.writeBoolean(state.gameOver);
                output.writeUTF(state.winner);
            }

            output.flush();

        }
        catch (IOException e) {

            closeServer();
        }
    }

    // Continuously send game state
    public void startSendingGameState() {

        Thread sendThread = new Thread(new Runnable() {

            public void run() {

                while (running) {

                    sendGameState();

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

        sendThread.start();
    }

    // Close connection
    public void closeServer() {

        running = false;

        try {

            if (socket != null) {
                socket.close();
            }

            if (serverSocket != null) {
                serverSocket.close();
            }

            System.out.println("Server Closed!");

        }
        catch (IOException e) {

            System.out.println(e.getMessage());
        }
    }
}

import java.awt.*;
import java.awt.event.*;
import javax.imageio.ImageIO;
import java.io.File;

public class HomeScreen extends Frame {

    Button hostButton;
    Button joinButton;
    Button exitButton;

    Label statusLabel;

    public HomeScreen() {

        setTitle("Pixel Pong");

        setSize(800, 500);

        setLayout(new BorderLayout());

        setLocationRelativeTo(null);

        setResizable(false);

        setBackground(new Color(15, 20, 40));

        // TITLE
        Label title = new Label(
            "PIXEL PONG",
            Label.CENTER
        );

        title.setFont(
            new Font("Arial", Font.BOLD, 40)
        );

        title.setForeground(Color.WHITE);

        // SUBTITLE
        Label subtitle = new Label(
            "MULTIPLAYER PADDLE BATTLE",
            Label.CENTER
        );

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        subtitle.setForeground(Color.LIGHT_GRAY);



// GAME LOGO
Panel logoPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 0, 0));
logoPanel.setBackground(new Color(15, 20, 40));

try {
    Image logo = ImageIO.read(
    getClass().getResource("/logo.png")
);

    Image scaledLogo = logo.getScaledInstance(
        75, 75, Image.SCALE_SMOOTH
    );

    Canvas logoCanvas = new Canvas() {

        public void paint(Graphics g) {
            g.drawImage(scaledLogo, 0, 0, 75, 75, this);
        }

        public Dimension getPreferredSize() {
            return new Dimension(75, 75);
        }
    };

    logoPanel.add(logoCanvas);

} catch (Exception ex) {
    System.out.println(
        "Logo could not be loaded: " + ex.getMessage()
    );
}


        // HEADER PANEL
        Panel headerPanel = new Panel(
            new GridLayout(2, 1, 5, 5)
        );

        headerPanel.setBackground(
            new Color(15, 20, 40)
        );

        headerPanel.setLayout(new GridLayout(3, 1, 5, 5));
headerPanel.add(logoPanel);
headerPanel.add(title);
headerPanel.add(subtitle);

        // BUTTONS
        hostButton = new Button("HOST GAME");

        joinButton = new Button("JOIN GAME");

        exitButton = new Button("EXIT");

        Font buttonFont = new Font(
            "Arial",
            Font.BOLD,
            18
        );

        hostButton.setFont(buttonFont);
        joinButton.setFont(buttonFont);
        exitButton.setFont(buttonFont);

        // BUTTON PANEL
        Panel buttonPanel = new Panel(
            new GridLayout(3, 1, 10, 15)
        );

        buttonPanel.setBackground(
            new Color(15, 20, 40)
        );

        buttonPanel.add(hostButton);
        buttonPanel.add(joinButton);
        buttonPanel.add(exitButton);

        // STATUS LABEL
        statusLabel = new Label(
            "Welcome to Pixel Pong!",
            Label.CENTER
        );

        statusLabel.setForeground(Color.WHITE);

        statusLabel.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        // ADD COMPONENTS
        add(headerPanel, BorderLayout.NORTH);

        add(buttonPanel, BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);

        // HOST GAME BUTTON
        hostButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                GameState state = new GameState();

                new GameWindow(state, true);

                statusLabel.setText(
                    "Host game started!"
                );
            }
        });

        // JOIN GAME BUTTON
        joinButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                openJoinDialog();
            }
        });

        // EXIT BUTTON
        exitButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                dispose();

                System.exit(0);
            }
        });

        // WINDOW CLOSING
        addWindowListener(new WindowAdapter() {

            public void windowClosing(WindowEvent e) {

                dispose();

                System.exit(0);
            }
        });

        setVisible(true);
    }

    // JOIN GAME DIALOG
    public void openJoinDialog() {

        Dialog dialog = new Dialog(
            this,
            "Join Game",
            true
        );

        dialog.setLayout(
            new GridLayout(3, 1, 10, 10)
        );

        Label instruction = new Label(
            "Enter Host IP Address:",
            Label.CENTER
        );

        TextField ipField = new TextField();

        Button connectButton = new Button("CONNECT");

        dialog.add(instruction);

        dialog.add(ipField);

        dialog.add(connectButton);

        connectButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                String ipAddress = ipField.getText().trim();

                if (ipAddress.isEmpty()) {

                    statusLabel.setText(
                        "Please enter IP Address!"
                    );

                    return;
                }

                dialog.dispose();

                GameState state = new GameState();

                GameWindow window = new GameWindow(
                    state,
                    false
                );

                window.startClient(ipAddress);

                statusLabel.setText(
                    "Connecting to Host..."
                );
            }
        });

        dialog.setSize(300, 150);

        dialog.setLocationRelativeTo(this);

        dialog.setVisible(true);
    }
}

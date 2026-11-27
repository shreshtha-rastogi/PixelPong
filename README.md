# Pixel Pong

### A Java-Based Real-Time Multiplayer Desktop Game

Pixel Pong is a two-player desktop game developed using Java. Inspired by the classic Pong arcade game, it allows two players to compete in a real-time paddle battle over a local network.

The application provides a graphical interface for hosting and joining multiplayer sessions, along with real-time game synchronization, score tracking, and match management.

---

## Overview

Pixel Pong demonstrates the implementation of Java desktop application development and network-based multiplayer communication. One player hosts the game, while another connects using the host's IP address.

The server manages the game state and communicates player movements and match updates to the connected client.

## Key Features

- **Two-Player Multiplayer:** Play against another player over a network.
- **Host and Join Functionality:** Create a game session or connect to an existing one using an IP address.
- **Real-Time Synchronization:** Continuously updates ball position, paddle movement, and player scores.
- **TCP Socket Communication:** Enables reliable communication between the host and client.
- **Score Management:** Tracks both players' scores and determines the winner.
- **Match Timer:** Displays the elapsed game time.
- **Rematch Support:** Allows the host to reset and start another match.
- **Graphical User Interface:** Provides an interactive desktop interface built with Java AWT.
- **Windows Application Packaging:** Includes an executable application and Windows installer with a bundled Java runtime.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java AWT | Graphical user interface |
| TCP Sockets | Network communication |
| Multithreading | Concurrent game and network operations |
| Java I/O Streams | Sending and receiving game data |
| JDK / jpackage | Application packaging |
| Windows EXE | Desktop installation and distribution |

## Game Controls

| Player | Controls | Action |
|---|---|---|
| Player 1 (Host) | W / S | Move paddle up / down |
| Player 2 (Client) | ↑ / ↓ | Move paddle up / down |

**Winning Condition:** The first player to reach 5 points wins the match.

## Getting Started

### Prerequisites

For running from source code:
- Java Development Kit (JDK)
- Windows operating system
- Network connectivity between the two computers for multiplayer gameplay

### Installation

**Option 1: Using the Windows Installer (Recommended)**

1. Navigate to the `installer_v4` directory.
2. Run `Pixel Pong-1.0.2.exe`.
3. Follow the installation instructions.
4. Launch Pixel Pong after installation.

The packaged application includes a bundled Java runtime, so a separate Java installation is not required to run this version.

**Option 2: Running the JAR File**

If Java is installed, execute:

```bash
java -jar PixelPong.jar
```

**Option 3: Running from Source Code**

Clone the repository:

```bash
git clone https://github.com/shreshtha-rastogi/PixelPong.git
```

Navigate to the project directory:

```bash
cd PixelPong
```

Compile the source files:

```cmd
if not exist build mkdir build
javac -d build src\*.java
```

Copy the game logo:

```cmd
copy src\logo.png build\logo.png
```

Run the application:

```cmd
java -cp build Main
```

## How to Play

1. Launch Pixel Pong on both computers.
2. On the first computer, select **HOST GAME**.
3. On the second computer, select **JOIN GAME**.
4. Enter the host computer's IP address and select **CONNECT**.
5. Once connected, both players can control their respective paddles.
6. The first player to score 5 points wins.

**Network Configuration:** Both computers should be able to communicate over the network. The application uses TCP port `5000`. If the connection is blocked, allow the application through Windows Firewall.

## Project Structure

```text
PixelPong/
│
├── src/                  # Java source code
│   ├── Main.java
│   ├── HomeScreen.java
│   ├── GameWindow.java
│   ├── GamePanel.java
│   ├── GameState.java
│   ├── GameServer.java
│   ├── GameClient.java
│   └── logo.png
│
├── build/                # Compiled class files
│
├── package/              # Packaged application files
│
├── dist/                 # Distributable application
│   └── Pixel Pong/
│       ├── app/
│       └── runtime/
│
├── installer_v4/         # Windows installer
│   └── Pixel Pong-1.0.2.exe
│
├── PixelPong.jar         # Executable JAR file
└── icon.ico              # Application icon
```

## Application Architecture

Pixel Pong follows a client-server architecture:

- **GameServer:** Creates the server socket, accepts the client connection, receives player movement, and sends game state updates.
- **GameClient:** Connects to the server, sends player movement, and receives synchronized game data.
- **GameState:** Maintains the ball position, paddle positions, scores, and match status.
- **GamePanel:** Handles gameplay rendering, keyboard input, and game-loop execution.
- **GameWindow:** Manages the game window, score display, timer, and rematch functionality.
- **HomeScreen:** Provides the main menu and host/join options.
- **Main:** Entry point of the application.

## Learning Outcomes

This project demonstrates practical implementation of:

- Object-Oriented Programming in Java
- Classes, Objects, and Encapsulation
- Java AWT and Event Handling
- Multithreading and Thread Synchronization
- TCP Client-Server Communication
- Exception Handling
- Java I/O Streams
- Desktop Application Packaging

## Future Enhancements

- Online multiplayer support beyond local networks.
- Improved game animations and visual effects.
- Additional game modes and difficulty levels.
- Enhanced connection and disconnection handling.

---

## Author

**Shreshtha Rastogi**

Developed as a Java desktop application project.

---

*Pixel Pong — A Classic Arcade Experience with Java Multiplayer Networking.*

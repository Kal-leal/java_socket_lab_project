package server;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private static final int PORT = 12345;
    private static final int THREAD_POOL_SIZE = 5;
    private static final ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    private static ServerSocket serverSocket;
    private static boolean running = false;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Enter command (start, stop, exit): ");
            String command = scanner.nextLine().trim().toLowerCase();
            if (command.equals("start") && !running) {
                startServer();
            } else if (command.equals("stop") && running) {
                stopServer();
            } else if (command.equals("exit")) {
                System.out.println("Server is exiting.");
                scanner.close();
                System.exit(0);
            } else {
                System.out.println("Invalid command or server already in that state.");
            }
        }
    }

    //Start server :3
    private static void startServer() {
        running = true;
        System.out.println("Server starting on port " + PORT + "...");

        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                String IP = String.valueOf(Inet4Address.getLocalHost());
                System.out.println("Server started on port " + PORT + " on: " + IP);

                while (running) {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + clientSocket.getInetAddress());
                    pool.execute(new ClientHandler(clientSocket));
                }
            } catch (IOException e) {
                if (running) {
                    System.out.println("Server error: " + e.getMessage());
                }
            } finally {
                stopServer();
            }
        }).start();
    }
    //STOPPING SERVER
    private static void stopServer() {
        if (!running) return;

        running = false;
        System.out.println("Stopping server...");
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                pool.shutdown();
            }
        } catch (IOException e) {
            System.out.println("Error closing server socket: " + e.getMessage());
        }
    }
}
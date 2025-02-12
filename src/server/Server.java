package server;

import utils.Logger;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Server {
    private static final int PORT = 12345;
    private static boolean running = true;
    private static final int THREAD_POOL_SIZE = 5;
    private static ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    private static Logger logger = new Logger(Server.class.getName());

    public static void main(String[] args) {
        logger.info("Server Starting...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            logger.info("Server started on port " + PORT);

            while (running) {
                Socket clientSocket = serverSocket.accept();
                logger.info("New client connected: " + clientSocket.getInetAddress());
                pool.execute(new ClientHandler(clientSocket));
            }
        } catch (IOException e) {
            logger.error("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

}

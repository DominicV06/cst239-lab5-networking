package edu.gcu.cst239.vatala.dominic.lab5.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import edu.gcu.cst239.vatala.dominic.lab5.service.DataService;
import edu.gcu.cst239.vatala.dominic.lab5.service.ParserService;

/** Accepts clients without blocking on an individual client's conversation. */
public class Server {
    private final ParserService parserService;

    public Server(ParserService parserService) {
        this.parserService = Objects.requireNonNull(parserService, "parserService");
    }

    public void start(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                // Each worker receives the same parser and its one shared DataService.
                Runnable worker = new ServerWorker(socket, parserService);
                new Thread(worker, "client-" + socket.getPort()).start();
            }
        } catch (IOException ex) {
            System.err.println("Server stopped: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        DataService sharedData = DataService.createWithSampleData();
        ParserService sharedParser = new ParserService(sharedData);
        new Server(sharedParser).start(5050);
    }
}

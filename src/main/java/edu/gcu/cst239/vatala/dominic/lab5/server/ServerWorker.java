package edu.gcu.cst239.vatala.dominic.lab5.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import edu.gcu.cst239.vatala.dominic.lab5.service.ParserService;

/** Runs one complete client session on its own thread. */
public final class ServerWorker implements Runnable {
    private final Socket clientSocket;
    private final ParserService parserService;

    public ServerWorker(Socket clientSocket, ParserService parserService) {
        this.clientSocket = Objects.requireNonNull(clientSocket, "clientSocket");
        this.parserService = Objects.requireNonNull(parserService, "parserService");
    }

    @Override
    public void run() {
        System.out.println("Client connected: " + clientSocket.getRemoteSocketAddress()
                + " [" + Thread.currentThread().getName() + "]");
        try (Socket socket = clientSocket;
             BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter output = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String command;
            while ((command = input.readLine()) != null) {
                if (command.equals(".")) {
                    output.println("Goodbye");
                    break;
                }
                output.println(parserService.processMessage(command));
            }
        } catch (IOException ex) {
            // Only this session fails; other client threads and the server remain running.
            System.err.println("Client session failed: " + ex.getMessage());
        } finally {
            System.out.println("Client disconnected [" + Thread.currentThread().getName() + "]");
        }
    }
}

package edu.gcu.cst239.vatala.dominic.lab5.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import edu.gcu.cst239.vatala.dominic.lab5.service.DataService;
import edu.gcu.cst239.vatala.dominic.lab5.service.ParserService;

/** Single-client-at-a-time TCP server. */
public class Server {
    private final ParserService parserService;
    public Server(ParserService parserService) { this.parserService = parserService; }

    public void start(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                handleClient(clientSocket); // Intentional: no thread, so a second client waits.
            }
        } catch (IOException ex) {
            System.err.println("Server error: " + ex.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        System.out.println("Client connected: " + socket.getRemoteSocketAddress());
        try (socket;
             BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter output = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String command;
            while ((command = input.readLine()) != null) {
                if (command.equals(".")) { output.println("Goodbye"); break; }
                output.println(parserService.processMessage(command));
            }
        } catch (IOException ex) {
            System.err.println("Client error: " + ex.getMessage());
        }
        System.out.println("Client disconnected");
    }

    public static void main(String[] args) {
        DataService dataService = DataService.createWithSampleData();
        ParserService parser = new ParserService(dataService);
        new Server(parser).start(5050);
    }
}

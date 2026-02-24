package app;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ServerSocket;
import app.internal.request.Request;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws FileNotFoundException, IOException, Exception {
        int port = 42069;
        try (var socket = new ServerSocket(port)) {
            System.out.println("Listening on: " + socket.getLocalSocketAddress());
            while (true) {
                Socket conn = socket.accept();
                System.out.println("Accepted connection from: " + conn.getInetAddress());
                var request = new Request(conn.getInputStream());
                var requestLine = request.getRequestLine();
                var headers = request.getHeaders();
                System.out.println(requestLine);
                System.out.println(headers);
            }
        }
    }
}

package app.internal.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;
import app.internal.request.Request;
import app.internal.response.HttpHandler;
import app.internal.response.Writer;


public class Server implements AutoCloseable {

    private ServerSocket serverSocket;
    private HttpHandler handler;
    private AtomicBoolean closed;

    private Server(ServerSocket serverSocket, HttpHandler handler) {
        this.serverSocket = serverSocket;
        this.handler = handler;
        this.closed = new AtomicBoolean();
    }

    public static Server serve(int port, HttpHandler handler) throws Exception {
        var socket = new ServerSocket(port);
        return new Server(socket, handler);
    }

    @Override
    public void close() throws Exception {
        System.out.println("Closing connection.");
        this.closed.set(true);
        this.serverSocket.close();
    }

    public void listen() throws Exception {
        while (true) {
            try {
                Socket conn = this.serverSocket.accept();
                System.out.println(conn.getInetAddress());
                Thread.ofVirtual().start(() -> {
                    try {
                        handle(conn);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                if (!this.closed.get()) {
                    throw e;
                }
            }
        }
    }

    public void handle(Socket conn) throws Exception {
        try (conn) {
            var req = new Request(conn.getInputStream());

            var writer = new Writer(conn.getOutputStream());

            this.handler.handle(req, writer);
        }
    }
}

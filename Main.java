import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws FileNotFoundException, IOException {

        try (var socket = new ServerSocket(42069)) {
            while (true) {
                Socket conn = socket.accept();
                System.out.println("Accepted connection from: " + conn.getInetAddress());
                Stream<String> in = lineReader(conn.getInputStream());
                in.forEach(str -> System.out.println(str));
                conn.close();
            }
        }
    }

    public static Stream<String> lineReader(InputStream in)
            throws FileNotFoundException, IOException {
        var lineArray = new ArrayList<String>();

        byte[] buffer = new byte[8];
        int bytesRead;
        String currentLine = "";
        try (var fileStream = in) {
            while (true) {

                bytesRead = fileStream.read(buffer);
                System.out.println(bytesRead);

                if (bytesRead == -1) {
                    lineArray.add(currentLine);
                    break;
                }

                var string = new String(buffer, 0, bytesRead);
                String[] parts = string.split("\n");

                for (int i = 0; i < parts.length - 1; i++) {
                    lineArray.add(currentLine + parts[i]);
                    currentLine = "";
                }

                currentLine += parts[parts.length - 1];
            }
            return lineArray.stream();
        }

    }
}

package app.internal.response;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import app.internal.request.Headers;

public class Writer {

    OutputStream writer;

    public Writer(OutputStream writer) {
        this.writer = writer;
    }

    public void writeStatusLine(StatusCode statusCode) throws Exception {
        this.writer.write(StatusLine.getStatusLine(statusCode).getBytes(StandardCharsets.UTF_8));
        writer.flush();
    }

    public void writeHeaders(Headers headers) throws Exception {
        headers.getHeaders().forEach(((k, v) -> {
            try {
                String header = k + ":" + " " + v + "\r\n";
                writer.write(header.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                System.out.println("Error writing response headers" + e.getMessage());
            }
        }));
        writer.write("\r\n".getBytes(StandardCharsets.UTF_8));
        writer.flush();
    }

    public int writeBody(byte[] b) throws Exception {
        writer.write(b);
        writer.flush();
        return b.length;
    }

    public int writeChunkedBody(byte[] b) {
        int chunkSize = b.length;
        int nTotal = 0;

        try {
            byte[] bytes =
                    (Integer.toHexString(chunkSize) + "\r\n").getBytes(StandardCharsets.UTF_8);
            writer.write(bytes);
            writer.flush();
            nTotal += bytes.length;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return nTotal;
        }

        try {
            writer.write(b);
            writer.flush();
            nTotal += b.length;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return nTotal;
        }

        try {
            byte[] bytes = "\r\n".getBytes(StandardCharsets.UTF_8);
            writer.write(bytes);
            writer.flush();
            nTotal += bytes.length;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return nTotal;
        }

        return nTotal;
    }

    public int writeChunkedBodyDone() {
        try {
            String bodyDoneString = "0\r\n";
            byte[] bodyDoneBytes = bodyDoneString.getBytes(StandardCharsets.UTF_8);
            writer.write(bodyDoneBytes);
            return bodyDoneBytes.length;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return 0;
        }
    }

    // public void writeTrailers(Headers headers) {
    // var trailerHeader = headers.getHeaderValue("Trailer");

    // }
}

package app;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import app.internal.request.Headers;
import app.internal.request.Request;
import app.internal.response.HttpHandler;
import app.internal.response.ResponseHeaders;
import app.internal.response.StatusCode;
import app.internal.response.Writer;
import app.internal.server.Server;

public class Main {
    public static void main(String[] args) throws FileNotFoundException, IOException, Exception {
        int port = 42069;

        HttpHandler handler = (req, w) -> {
            String requestTarget = req.getRequestLine().getRequestTarget();

            System.out.println(requestTarget);

            if (requestTarget.startsWith("/httpbin")) {
                try {
                    proxyHandler(req, w);
                } catch (Exception e) {

                    e.printStackTrace();
                }
                return;
            }

            if (requestTarget.equals("/yourproblem")) {
                try {
                    handler400(req, w);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
                return;
            }

            if (requestTarget.equals("/myproblem")) {
                try {
                    handler500(req, w);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
                return;
            }

            if (requestTarget.equals("/video")) {
                try {
                    handlerVideo(req, w);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return;
            }

            try {
                handler200(req, w);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        };

        try (Server serv = Server.serve(port, handler)) {
            serv.listen();
        }
    }

    private static void handlerVideo(Request req, Writer w) throws Exception {
        var path = Paths.get("assets/vim.mp4");

        byte[] video = new byte[0];

        try {
            video = Files.readAllBytes(path);

        } catch (IOException e) {
            System.out.println("Couldn't read the file " + e.getMessage());
        }

        var headers = ResponseHeaders.getDefaultHeaders(video.length);

        headers.override("Content-Type", "video/mp4");

        w.writeStatusLine(StatusCode.Success);

        w.writeHeaders(headers);

        w.writeBody(video);
    }

    private static void proxyHandler(Request req, Writer writer) throws Exception {
        var client = HttpClient.newHttpClient();
        String url = "https://httpbin.org"
                + req.getRequestLine().getRequestTarget().replaceFirst("/httpbin", "");
        var proxyReq = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        InputStream body = null;

        try {
            HttpResponse<InputStream> res =
                    client.send(proxyReq, HttpResponse.BodyHandlers.ofInputStream());
            body = res.body();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            try {
                handler500(req, writer);
            } catch (Exception ex) {
                System.out.println(ex.getMessage());
            }
        }

        writer.writeStatusLine(StatusCode.Success);
        var headers = ResponseHeaders.getDefaultHeaders(0);
        headers.removeHeader("Content-Length");
        headers.override("Transfer-Encoding", "chunked");
        headers.appendHeader("Trailers", "X-Content-SHA256");
        headers.appendHeader("Trailers", "X-Content-Length");
        writer.writeHeaders(headers);

        int chunkSize = 1024;
        byte[] totalBody = new byte[0];
        byte[] buff = new byte[chunkSize];
        while (true) {
            int n = body.read(buff);

            if (n == -1) {
                break;
            }

            byte[] readChunk = Arrays.copyOfRange(buff, 0, n);

            int prevSize = totalBody.length;

            totalBody = Arrays.copyOfRange(totalBody, 0, prevSize + n);

            System.arraycopy(readChunk, 0, totalBody, prevSize, n);


            writer.writeChunkedBody(readChunk);
        }

        writer.writeChunkedBodyDone();

        var hashedBody = MessageDigest.getInstance("SHA-256").digest(totalBody);

        var trailerHeaders = new Headers();

        trailerHeaders.appendHeader("X-Content-SHA256", HexFormat.of().formatHex(hashedBody));
        trailerHeaders.appendHeader("X-Content-Length", Integer.toString(totalBody.length));

        writer.writeHeaders(trailerHeaders);

    }

    private static void handler500(Request req, Writer w) throws Exception {
        w.writeStatusLine(StatusCode.InternalServerError);
        byte[] body = """
                    <html>
                    <head>
                    <title>500 Internal Server Error</title>
                    </head>
                    <body>
                    <h1>Internal Server Error</h1>
                    <p>Okay, you know what? This one is on me.</p>
                    </body>
                    </html>
                """.getBytes(StandardCharsets.UTF_8);
        var headers = ResponseHeaders.getDefaultHeaders(body.length);

        headers.override("Content-Type", "text/html");
        System.out.println(body.length);

        w.writeHeaders(headers);

        w.writeBody(body);
    }

    private static void handler400(Request req, Writer w) throws Exception {
        w.writeStatusLine(StatusCode.BadRequest);
        byte[] body = """
                    <html>
                        <head>
                            <title>400 Bad Request</title>
                        </head>
                        <body>
                            <h1>Bad Request</h1>
                            <p>Your request honestly kinda sucked.</p>
                        </body>
                    </html>
                """.getBytes(StandardCharsets.UTF_8);
        var headers = ResponseHeaders.getDefaultHeaders(body.length);

        System.out.println(body.length);

        headers.override("Content-Type", "text/html");

        w.writeHeaders(headers);

        w.writeBody(body);
    }

    private static void handler200(Request req, Writer w) throws Exception {
        w.writeStatusLine(StatusCode.Success);
        byte[] body = """
                <html>
                    <head>
                        <title>200 OK</title>
                    </head>
                    <body>
                        <h1>Success!</h1>
                        <p>Your request was an absolute banger.</p>
                    </body>
                </html>
                """.getBytes(StandardCharsets.UTF_8);
        var headers = ResponseHeaders.getDefaultHeaders(body.length);

        headers.override("Content-Type", "text/html");

        w.writeHeaders(headers);

        w.writeBody(body);
    }
}

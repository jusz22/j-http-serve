package app.internal.request;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Map;

public class Request {
    enum requestState {
        Initialized, Done, ParsingHeaders, ParsingBody
    }

    private RequestLine requestLine;
    private Headers headers;
    private Body body;
    private requestState state;

    public Request(InputStream stream) throws Exception {
        this.body = new Body(new byte[0]);
        this.headers = new Headers();
        requestFromReader(stream);
    }

    private void requestFromReader(InputStream stream) throws Exception {
        try {
            int bufferSize = 8;
            byte[] buffer = new byte[bufferSize];
            this.state = requestState.Initialized;
            int readToIndex = 0;

            while (requestState.Done != this.state) {
                if (readToIndex >= buffer.length) {
                    byte[] newBuffer = Arrays.copyOf(buffer, buffer.length * 2);
                    buffer = newBuffer;
                }

                int numBytesRead = stream.read(buffer, readToIndex, buffer.length - readToIndex);

                if (numBytesRead == -1) {
                    if (this.state != requestState.Done) {
                        throw new Exception("incomplete request in state: " + this.state);
                    }
                    break;
                }

                readToIndex += numBytesRead;

                int numBytesParsed = parse(Arrays.copyOfRange(buffer, 0, readToIndex));

                buffer = Arrays.copyOfRange(buffer, numBytesParsed, readToIndex + numBytesParsed);
                readToIndex -= numBytesParsed;
            }

        } catch (IOException e) {
            System.out.println("Stream reading error" + e.getMessage());
        }
    }


    private Map.Entry<RequestLine, Integer> parseRequestLine(byte[] bytes) throws Exception {
        var sb = new StringBuilder();
        sb.append(new String(bytes));
        int idx = sb.indexOf("\r\n");
        if (idx == -1) {
            return Map.entry(new RequestLine(), 0);
        }

        RequestLine requestLine = requestLineFromString(sb.substring(0, idx).toString());
        return Map.entry(requestLine, idx + 2);
    }

    private RequestLine requestLineFromString(String string) throws Exception {
        String[] parts = string.split(" ");

        if (parts.length != 3) {
            throw new Exception("Wrongly formated request line: " + string);
        }

        String method = parts[0];

        for (char c : method.toCharArray()) {
            if (c < 'A' || c > 'Z') {
                throw new Exception("Wrong method: " + method);
            }
        }

        String[] versionParts = parts[2].split("/");

        if (versionParts.length != 2) {
            throw new Exception("malformed start-line" + string);
        }

        if (!versionParts[0].equals("HTTP")) {
            throw new Exception("Wrong protocol: " + versionParts[0]);
        }

        if (!versionParts[1].equals("1.1")) {
            throw new Exception("Wrong version: " + versionParts[1]);
        }

        return new RequestLine(method, parts[1], parts[2]);
    }

    private int parse(byte[] data) throws Exception {
        int totalBytesParsed = 0;

        while (requestState.Done != this.state) {
            byte[] dataToParse = Arrays.copyOfRange(data, totalBytesParsed, data.length);
            int numBytesParsed = parseSingle(dataToParse);

            totalBytesParsed += numBytesParsed;

            if (numBytesParsed == 0) {
                break;
            }

        }
        return totalBytesParsed;
    }

    private int parseSingle(byte[] data) throws Exception {
        switch (this.state) {
            case Initialized:
                var parsedReqLine = parseRequestLine(data);
                if ((int) parsedReqLine.getValue() == 0) {

                    return 0;
                }

                this.requestLine = parsedReqLine.getKey();
                this.state = requestState.ParsingHeaders;
                return parsedReqLine.getValue();

            case ParsingHeaders:
                Map.Entry<Integer, Boolean> parseResult = this.headers.parse(data);

                boolean done = parseResult.getValue();
                int numBytesParsed = parseResult.getKey();

                if (done) {
                    this.state = requestState.ParsingBody;
                }

                return numBytesParsed;

            case ParsingBody:
                String contentLengthStr = this.headers.getHeaderValue("content-length");

                if (contentLengthStr == null) {
                    this.state = requestState.Done;
                    return data.length;
                }

                int bodyBufferSize = this.body.appendData(data);

                int contentLength = Integer.parseInt(contentLengthStr);

                if (bodyBufferSize > contentLength) {
                    throw new Exception("Content-Length to large");
                }

                if (bodyBufferSize == contentLength) {
                    this.state = requestState.Done;
                }

                return data.length;

            case Done:
                throw new Exception("Trying to read data in done state");

            default:
                throw new Exception("Unknown state");
        }
    }

    @Override
    public String toString() {
        return "Request{" + "requestLine=" + requestLine + '}';
    }

    public RequestLine getRequestLine() {
        return this.requestLine;
    }

    public Headers getHeaders() {
        return this.headers;
    }

    public Body getBody() {
        return this.body;
    }
}

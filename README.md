# j-http-serve

A partial HTTP/1.1 server implementation in Java with support for request parsing, response handling, HTTP proxying, and chunked transfer encoding.

## Features

- **HTTP/1.1 Protocol Implementation**: Full HTTP/1.1 request and response handling
- **Request Parsing**: Parses HTTP request line, headers, and body
- **Response Writing**: Writes HTTP status lines, headers, and body content
- **Virtual Thread Support**: Uses Java virtual threads for concurrent connection handling
- **HTTP Proxying**: Proxy requests to external HTTP services (e.g., httpbin.org)
- **Chunked Transfer Encoding**: Support for streaming responses with chunked encoding
- **Trailers Support**: HTTP/1.1 trailer headers for additional metadata
- **Custom Handlers**: Extensible handler system for request routing and processing
- **Status Codes**: HTTP status code support (200, 400, 500)

## Project Structure

```
app/
├── Main.java                 # Entry point with example handlers
└── internal/
    ├── request/
    │   ├── Body.java        # HTTP request body parsing
    │   ├── Headers.java     # HTTP headers management
    │   ├── Request.java     # Complete HTTP request parsing
    │   └── RequestLine.java # Request line parsing (method, target, version)
    ├── response/
    │   ├── HttpHandler.java      # Functional handler interface
    │   ├── ResponseHeaders.java  # Response headers management
    │   ├── StatusCode.java       # HTTP status codes enum
    │   ├── StatusLine.java       # Status line generation
    │   └── Writer.java           # Response writing
    └── server/
        └── Server.java      # HTTP server with socket management
```

## Quick Start

### Prerequisites
- Java 21+

### Running the Server

The server runs on port `42069` by default. You can customize this in `Main.java`:

```java
int port = 42069;
HttpHandler handler = (req, w) -> {
    // Handle requests
};

try (Server serv = Server.serve(port, handler)) {
    serv.listen();
}
```

### Building

Windows

```powershell
mkdir bin
javac -d bin (Get-ChildItem -Recurse *.java)
```
Linux

```bash
mkdir bin
javac -d bin **/*.java
```

### Running

```bash
java -cp bin app.Main
```


## 📋 Example Endpoints

The included `Main.java` demonstrates several handler examples:

- **`GET /`** - Returns 200 OK with default response
- **`GET /yourproblem`** - Returns 400 Bad Request
- **`GET /myproblem`** - Returns 500 Internal Server Error
- **`GET /video`** - Streams a video file (`assets/vid.mp4`)
- **`GET /httpbin/*`** - Proxies requests to httpbin.org

##  Usage Example

### Create a Custom Handler

```java
HttpHandler handler = (request, writer) -> {
    String target = request.getRequestLine().getRequestTarget();
    
    if (target.equals("/hello")) {
        writer.writeStatusLine(StatusCode.Success);
        byte[] body = "Hello".getBytes(StandardCharsets.UTF8);
        writer.writeHeaders(ResponseHeaders.getDefaultHeaders(body.length));
        writer.writeBody(body);
    } else {
        writer.writeStatusLine(StatusCode.BadRequest);
        writer.writeHeaders(ResponseHeaders.getDefaultHeaders(0));
    }
};

try (Server server = Server.serve(8080, handler)) {
    server.listen();
}
```


##  Key Classes

### `Server`
Manages socket connections and delegates requests to handlers using virtual threads.

```java
Server serv = Server.serve(port, handler);
serv.listen();
```

### `Request`
Parses incoming HTTP requests from an InputStream, handling request line, headers, and body.

### `Writer`
Writes HTTP responses with status lines, headers, and body content.

### `HttpHandler`
Functional interface for processing requests:

```java
@FunctionalInterface
public interface HttpHandler {
    void handle(Request req, Writer resWriter);
}
```

## 📝 Request Parsing

The `Request` class implements a state machine for parsing:
1. **Initialized** - Start state
2. **ParsingHeaders** - Parse request line and headers
3. **ParsingBody** - Parse request body
4. **Done** - Parsing complete



## 📄 License

MIT License - Copyright (c) 2026 JanJ

See [LICENSE](LICENSE) for details.


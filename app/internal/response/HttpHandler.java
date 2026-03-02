package app.internal.response;

import app.internal.request.Request;

@FunctionalInterface
public interface HttpHandler {

    void handle(Request req, Writer resWriter);
}

package app.internal.response;

import app.internal.request.Headers;

public class ResponseHeaders {


    private ResponseHeaders() {}

    public static Headers getDefaultHeaders(int contentLen) {
        var headers = new Headers();
        headers.appendHeader("Content-Length", " " + Integer.toString(contentLen));
        headers.appendHeader("Connection", " close");
        headers.appendHeader("Content-Type", " text/plain");
        return headers;
    }
}

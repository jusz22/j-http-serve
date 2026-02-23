package app.internal.request;

class RequestLine {
    private String method;
    private String httpVersion;
    private String requestTarget;

    RequestLine() {}

    RequestLine(String method, String requestTarget, String httpVersion) throws Exception {
        this.method = method;
        this.requestTarget = requestTarget;
        this.httpVersion = httpVersion;
    }

    @Override
    public String toString() {
        return "RequestLine{" + "method='" + method + '\'' + ", httpVersion='" + httpVersion + '\''
                + ", requestTarget='" + requestTarget + '\'' + '}';
    }

}

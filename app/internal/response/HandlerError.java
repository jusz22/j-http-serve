package app.internal.response;


public class HandlerError {
    private String message;
    private StatusCode statusCode;

    public HandlerError(String message, StatusCode statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }

    public String getMessage() {
        return message;
    }

    public StatusCode getStatusCode() {
        return statusCode;
    }

}

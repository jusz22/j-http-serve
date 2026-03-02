package app.internal.response;


public class StatusLine {

    public static String getStatusLine(StatusCode statusCode) {
        String statusLine = "";

        switch (statusCode) {
            case Success:
                statusLine = "OK";
                break;
            case BadRequest:
                statusLine = "Bad Request";
                break;
            case InternalServerError:
                statusLine = "Internal Server Error";
                break;
            default:
                break;
        }
        return "HTTP/1.1 " + Integer.toString(statusCode.getValue()) + " " + statusLine + "\r\n";
    }
}

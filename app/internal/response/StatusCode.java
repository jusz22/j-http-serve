package app.internal.response;

public enum StatusCode {
    Success(200), BadRequest(400), InternalServerError(500);

    private final int value;

    StatusCode(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}

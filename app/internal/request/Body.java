package app.internal.request;

import java.nio.ByteBuffer;

public class Body {
    private byte[] body;

    Body(byte[] body) {
        this.body = body;
    }

    public int appendData(byte[] data) {
        int newLength = this.body.length + data.length;
        this.body = ByteBuffer.allocate(newLength).put(this.body).put(data).array();
        return newLength;
    }

    @Override
    public String toString() {
        return new String(body);
    }
}

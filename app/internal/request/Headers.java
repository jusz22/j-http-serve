package app.internal.request;

import java.util.HashMap;
import java.util.Map;

public class Headers {
    private Map<String, String> headers;

    Headers() {
        this.headers = new HashMap<String, String>();
    }

    public Map.Entry<Integer, Boolean> parse(byte[] data) throws Exception {

        var string = new String(data);


        int idx = string.indexOf("\r\n");

        if (idx == -1) {
            return Map.entry(0, false);
        }

        if (idx == 0) {
            return Map.entry(2, true);
        }

        string = string.substring(0, idx);

        String[] parts = string.split(":", 2);

        String key = parts[0].toLowerCase();

        if (!key.equals(key.stripTrailing())) {
            throw new Exception("invalid header name:" + key);
        }

        String value = parts[1].strip();
        key = key.strip();

        if (!isValidToken(key.toCharArray())) {
            throw new Exception("invalid token in header: " + key);
        }


        this.appendHeader(Map.entry(key, value));


        return Map.entry(idx + 2, false);
    }

    private void appendHeader(Map.Entry<String, String> header) {
        String key = header.getKey();

        if (this.headers.containsKey(key)) {
            String val = this.headers.get(key);

            val = val + ", " + header.getValue();;
        }
        this.headers.put(key, header.getValue());
    }

    private boolean isValidToken(char[] data) {
        for (char c : data) {
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == '-')) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return "Headers{" + "headers=" + headers + '}';
    }
}

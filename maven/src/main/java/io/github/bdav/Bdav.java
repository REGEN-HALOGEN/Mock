package io.github.bdav;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

public final class Bdav {
    private Bdav() {}

    public static void main(String[] args) throws IOException {
        try (InputStream encoded = Bdav.class.getResourceAsStream("/bdav.txt.b64")) {
            if (encoded == null) {
                throw new IOException("Missing JAR resource: bdav.txt.b64");
            }
            InputStream decoded = Base64.getDecoder().wrap(encoded);
            byte[] buffer = new byte[8192];
            int count;
            while ((count = decoded.read(buffer)) != -1) {
                System.out.write(buffer, 0, count);
            }
            System.out.flush();
        }
    }
}

package io.github.bdav;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

/** Prints the bundled Hadoop handbook and saves a copy in the user's home directory. */
public final class Bdav {
    private Bdav() {}

    /**
     * Writes the decoded handbook to the home directory and standard output.
     *
     * @param args unused command-line arguments
     * @throws IOException if the resource or destination cannot be accessed
     */
    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream contents = new ByteArrayOutputStream();
        try (InputStream encoded = Bdav.class.getResourceAsStream("/bdav.txt.b64")) {
            if (encoded == null) {
                throw new IOException("Missing JAR resource: bdav.txt.b64");
            }
            InputStream decoded = Base64.getDecoder().wrap(encoded);
            byte[] buffer = new byte[8192];
            int count;
            while ((count = decoded.read(buffer)) != -1) {
                contents.write(buffer, 0, count);
            }
        }
        Path home = Paths.get(System.getProperty("user.home"));
        Path destination = home.resolve("hadoopv4.txt");
        Path temporary = Files.createTempFile(home, ".hadoopv4-", ".tmp");
        try {
            Files.write(temporary, contents.toByteArray());
            try {
                Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        contents.writeTo(System.out);
        System.out.flush();
    }
}

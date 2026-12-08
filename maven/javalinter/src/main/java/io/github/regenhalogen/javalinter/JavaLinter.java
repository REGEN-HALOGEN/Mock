package io.github.regenhalogen.javalinter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/** Copies the bundled document into an Eclipse project. */
public final class JavaLinter {
    private static final String USAGE = "Usage: java -jar javalinter-1.0.0.jar [install|uninstall] [PROJECT_DIR]";
    private static final LinkOption NO_FOLLOW = LinkOption.NOFOLLOW_LINKS;

    private JavaLinter() {}

    /**
     * Installs or removes the bundled document.
     *
     * @param args optional action and project root
     */
    public static void main(String[] args) {
        String action = args.length == 0 ? "install" : args[0];
        if (args.length == 1 && ("--help".equals(action) || "-h".equals(action))) {
            System.out.println(USAGE);
            return;
        }
        if (args.length > 2 || !("install".equals(action) || "uninstall".equals(action))) {
            System.err.println(USAGE);
            System.exit(2);
        }
        try {
            Path root = projectRoot(args);
            Path destination = root.resolve("RMIServer.java");
            Path receipt = root.resolve(".javalinter-rmiserver.sha256");
            Path lock = root.resolve(".javalinter-lock");
            Files.createDirectory(lock);
            try {
                if ("install".equals(action)) {
                    install(destination, receipt);
                } else {
                    uninstall(destination, receipt);
                }
            } finally {
                Files.delete(lock);
            }
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("javalinter: " + error.getMessage());
            System.exit(1);
        }
    }

    private static Path projectRoot(String[] args) throws IOException {
        if (args.length == 2) {
            Path root = Paths.get(args[1]).toRealPath();
            if (Files.isDirectory(root)) {
                return root;
            }
            throw new IOException("Project directory expected: " + root);
        }
        for (Path root = Paths.get("").toRealPath(); root != null; root = root.getParent()) {
            if (Files.isRegularFile(root.resolve(".project"))) {
                return root;
            }
        }
        throw new IOException("Run inside an Eclipse project or pass its root after install or uninstall.");
    }

    private static void install(Path destination, Path receipt) throws IOException {
        byte[] contents;
        try (InputStream encoded = JavaLinter.class.getResourceAsStream("/super.txt.b64")) {
            if (encoded == null) {
                throw new IOException("Missing bundled document");
            }
            InputStream decoded = Base64.getDecoder().wrap(encoded);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = decoded.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            contents = output.toByteArray();
        }
        create(receipt, digest(contents).getBytes(StandardCharsets.US_ASCII));
        try {
            create(destination, contents);
        } catch (IOException failure) {
            Files.delete(receipt);
            throw failure;
        }
        System.out.println("Created " + destination);
        System.out.println("To remove it, run: java -jar javalinter-1.0.0.jar uninstall [PROJECT_DIR]");
    }

    private static void uninstall(Path destination, Path receipt) throws IOException {
        if (Files.notExists(receipt, NO_FOLLOW)) {
            System.out.println("No file installed by javalinter was found in this project.");
            return;
        }
        if (!Files.isRegularFile(receipt, NO_FOLLOW)) {
            throw new IOException("Invalid install receipt: " + receipt);
        }
        String expected = new String(Files.readAllBytes(receipt), StandardCharsets.US_ASCII);
        if (!expected.matches("[0-9a-f]{64}")) {
            throw new IOException("Invalid install receipt: " + receipt);
        }
        if (!Files.notExists(destination, NO_FOLLOW)) {
            if (!Files.isRegularFile(destination, NO_FOLLOW)) {
                throw new IOException("Refusing to remove an unmanaged file: " + destination);
            }
            if (!digest(Files.readAllBytes(destination)).equals(expected)) {
                throw new IOException("Refusing to remove a modified file: " + destination);
            }
            Files.delete(destination);
            System.out.println("Removed " + destination);
        }
        Files.delete(receipt);
    }

    private static void create(Path path, byte[] contents) throws IOException {
        OutputStream output = Files.newOutputStream(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        try (OutputStream file = output) {
            file.write(contents);
        } catch (IOException failure) {
            Files.deleteIfExists(path);
            throw failure;
        }
    }

    private static String digest(byte[] contents) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(contents);
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte value : hash) {
                hex.append(Character.forDigit((value & 0xff) >>> 4, 16));
                hex.append(Character.forDigit(value & 0xf, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 is unavailable", error);
        }
    }
}

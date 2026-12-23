package net.itsthesky.disky5.api.emotes;

import net.dv8tion.jda.api.entities.Icon;
import net.dv8tion.jda.api.requests.RestAction;
import net.dv8tion.jda.api.utils.FileUpload;
import net.itsthesky.disky5.DiSky5;
import net.itsthesky.disky5.core.DiSkyRuntimeHandler;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.function.Function;

public final class ImageSource {

    private ImageSource() {}

    public static final int MAX_ICON_BYTES = 10 * 1024 * 1024;

    public enum Format { PNG, JPEG, GIF, WEBP, LOTTIE }

    public static byte[] read(Object source, int maxBytes, String what) {
        String label = label(source);
        byte[] data;
        try (InputStream stream = open(source)) {
            data = stream.readNBytes(maxBytes + 1);
        } catch (IOException | UncheckedIOException ex) {
            String reason = ex instanceof FileNotFoundException ? "not found" : ex.getMessage();
            // No cause attached: DiscordError reports the deepest cause's message, which would hide this one.
            throw new IllegalArgumentException("could not read the " + what + " from " + label + ": " + reason);
        }
        if (data.length == 0)
            throw new IllegalArgumentException("the " + what + " read from " + label + " is empty");
        if (data.length > maxBytes)
            throw new IllegalArgumentException("the " + what + " read from " + label + " is larger than "
                + maxBytes / 1024 + " KB, the maximum Discord accepts");
        return data;
    }

    public static Icon icon(Object source, int maxBytes, String what) {
        byte[] data = read(source, maxBytes, what);
        Format format = detect(data);
        Icon.IconType type = format == null ? null : switch (format) {
            case PNG -> Icon.IconType.PNG;
            case JPEG -> Icon.IconType.JPEG;
            case GIF -> Icon.IconType.GIF;
            case WEBP -> Icon.IconType.WEBP;
            case LOTTIE -> null;
        };
        if (type == null)
            throw new IllegalStateException("the " + what + " is not a PNG, JPEG, GIF or WEBP image");
        return Icon.from(data, type);
    }

    // A null or blank source removes the image. Reading it can take seconds, so it never happens on the main thread.
    public static void upload(@Nullable String source, String what, Function<Icon, RestAction<?>> change) {
        Runnable task = () -> change.apply(
            source == null || source.isBlank() ? null : icon(source, MAX_ICON_BYTES, what)).complete();
        if (!Bukkit.isPrimaryThread()) {
            task.run();
            return;
        }
        Bukkit.getScheduler().runTaskAsynchronously(DiSky5.getInstance(), () -> {
            try {
                task.run();
            } catch (Throwable t) {
                DiSkyRuntimeHandler.error(t);
            }
        });
    }

    public static @Nullable Format detect(byte[] data) {
        if (startsWith(data, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A))
            return Format.PNG;
        if (startsWith(data, 0, 0xFF, 0xD8, 0xFF))
            return Format.JPEG;
        if (startsWith(data, 0, 'G', 'I', 'F', '8'))
            return Format.GIF;
        if (startsWith(data, 0, 'R', 'I', 'F', 'F') && startsWith(data, 8, 'W', 'E', 'B', 'P'))
            return Format.WEBP;
        int i = startsWith(data, 0, 0xEF, 0xBB, 0xBF) ? 3 : 0;
        while (i < data.length && Character.isWhitespace(data[i]))
            i++;
        return i < data.length && data[i] == '{' ? Format.LOTTIE : null;
    }

    private static InputStream open(Object source) throws IOException {
        if (source instanceof FileUpload upload)
            return upload.getData();
        String value = String.valueOf(source).trim();
        if (value.startsWith("http://") || value.startsWith("https://"))
            return URI.create(value).toURL().openStream();
        File file = new File(value);
        if (!file.isFile())
            throw new IllegalArgumentException("the file '" + value + "' does not exist "
                + "(give a local path, an http(s) URL or a file upload)");
        return new FileInputStream(file);
    }

    private static String label(Object source) {
        return source instanceof FileUpload upload
            ? "the file upload '" + upload.getName() + "'"
            : "'" + source + "'";
    }

    private static boolean startsWith(byte[] data, int offset, int... prefix) {
        if (data.length < offset + prefix.length)
            return false;
        for (int i = 0; i < prefix.length; i++)
            if ((data[offset + i] & 0xFF) != prefix[i])
                return false;
        return true;
    }
}

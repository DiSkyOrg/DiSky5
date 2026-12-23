package net.itsthesky.disky5.api.messages;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Duration and waveform of the two audio formats a voice message can be made from, without a decoder. */
public record VoiceMessageAudio(String mimeType, String extension, double seconds, byte[] waveform) {

    private static final int MAX_POINTS = 256;
    private static final int POINTS_PER_SECOND = 10;
    private static final int OPUS_RATE = 48_000;

    public static VoiceMessageAudio read(byte[] data) {
        if (matches(data, 0, "OggS"))
            return oggOpus(data);
        if (matches(data, 0, "RIFF") && matches(data, 8, "WAVE"))
            return wav(data);
        String got = matches(data, 0, "ID3") || data.length > 1 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xE0) == 0xE0
            ? "an MP3 file" : matches(data, 0, "fLaC") ? "a FLAC file" : matches(data, 4, "ftyp") ? "an MP4/M4A file"
            : "an unknown format";
        throw new IllegalArgumentException("a voice message must be an OGG Opus or PCM WAV file, this is " + got
            + "; convert it first, for instance 'ffmpeg -i input.mp3 -c:a libopus output.ogg'");
    }

    private static VoiceMessageAudio wav(byte[] data) {
        ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        int format = 0, channels = 0, rate = 0, blockAlign = 0, bits = 0;
        int start = -1, length = 0;
        for (int pos = 12; pos + 8 <= data.length; ) {
            long size = buffer.getInt(pos + 4) & 0xFFFFFFFFL;
            int body = pos + 8;
            int available = (int) Math.min(size, data.length - body);
            if (matches(data, pos, "fmt ") && available >= 16) {
                format = buffer.getShort(body) & 0xFFFF;
                channels = buffer.getShort(body + 2) & 0xFFFF;
                rate = buffer.getInt(body + 4);
                blockAlign = buffer.getShort(body + 12) & 0xFFFF;
                bits = buffer.getShort(body + 14) & 0xFFFF;
                if (format == 0xFFFE && available >= 26)
                    format = buffer.getShort(body + 24) & 0xFFFF;
            } else if (matches(data, pos, "data")) {
                start = body;
                length = available;
            }
            long next = body + size + (size & 1);
            if (next > data.length)
                break;
            pos = (int) next;
        }
        boolean integer = format == 1 && (bits == 8 || bits == 16 || bits == 24 || bits == 32);
        boolean floating = format == 3 && bits == 32;
        if (!integer && !floating)
            throw new IllegalArgumentException("only uncompressed PCM WAV files (8, 16, 24 or 32 bit) can be sent "
                + "as voice messages; convert this one, for instance to OGG Opus");
        if (channels < 1 || rate < 1 || blockAlign < channels * (bits / 8) || start < 0 || length < blockAlign)
            throw new IllegalArgumentException("this WAV file holds no readable audio");

        int frames = length / blockAlign;
        double seconds = (double) frames / rate;
        double[] levels = new double[points(seconds)];
        for (int frame = 0; frame < frames; frame++) {
            int bucket = (int) ((long) frame * levels.length / frames);
            for (int channel = 0; channel < channels; channel++) {
                int at = start + frame * blockAlign + channel * (bits / 8);
                double sample = floating ? Math.abs(buffer.getFloat(at)) : switch (bits) {
                    case 8 -> Math.abs((data[at] & 0xFF) - 128) / 128.0;
                    case 16 -> Math.abs(buffer.getShort(at)) / 32768.0;
                    case 24 -> Math.abs((data[at] & 0xFF) | (data[at + 1] & 0xFF) << 8 | data[at + 2] << 16) / 8388608.0;
                    default -> Math.abs((double) buffer.getInt(at)) / 2147483648.0;
                };
                levels[bucket] = Math.max(levels[bucket], sample);
            }
        }
        return new VoiceMessageAudio("audio/wav", "wav", seconds, scale(levels));
    }

    private static VoiceMessageAudio oggOpus(byte[] data) {
        ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        List<int[]> audio = new ArrayList<>();
        Integer stream = null;
        long lastGranule = -1;
        int preSkip = 0;
        int packets = 0;
        for (int pos = 0; pos + 27 <= data.length && matches(data, pos, "OggS"); ) {
            int segments = data[pos + 26] & 0xFF;
            int body = pos + 27 + segments;
            if (body > data.length)
                break;
            int size = 0;
            for (int i = 0; i < segments; i++)
                size += data[pos + 27 + i] & 0xFF;
            if (body + size > data.length)
                break;
            int serial = buffer.getInt(pos + 14);
            if (stream == null)
                stream = serial;
            if (serial == stream) {
                int offset = body;
                for (int i = 0; i < segments; i++) {
                    int length = data[pos + 27 + i] & 0xFF;
                    packet.write(data, offset, length);
                    offset += length;
                    if (length == 255)
                        continue;
                    byte[] bytes = packet.toByteArray();
                    packet.reset();
                    if (packets == 0) {
                        if (bytes.length < 19 || !matches(bytes, 0, "OpusHead"))
                            throw new IllegalArgumentException("this OGG file is not Opus (Vorbis for instance); "
                                + "convert it with 'ffmpeg -i input.ogg -c:a libopus output.ogg'");
                        preSkip = (bytes[10] & 0xFF) | (bytes[11] & 0xFF) << 8;
                    } else if (packets > 1 && bytes.length > 0) {
                        audio.add(new int[]{opusSamples(bytes), bytes.length});
                    }
                    packets++;
                }
                long granule = buffer.getLong(pos + 6);
                if (granule != -1)
                    lastGranule = granule;
            }
            pos = body + size;
        }
        long total = audio.stream().mapToLong(a -> a[0]).sum();
        double seconds = (lastGranule - preSkip) / (double) OPUS_RATE;
        if (total <= 0 || seconds <= 0)
            throw new IllegalArgumentException("this OGG file holds no readable audio");

        // Without a decoder, the size of an Opus packet per unit of time stands in for its loudness.
        int points = points(seconds);
        double[] bytes = new double[points];
        double[] samples = new double[points];
        long at = 0;
        for (int[] frame : audio) {
            int bucket = (int) Math.min(points - 1, at * points / total);
            bytes[bucket] += frame[1];
            samples[bucket] += frame[0];
            at += frame[0];
        }
        double[] levels = new double[points];
        for (int i = 0; i < points; i++)
            levels[i] = samples[i] > 0 ? bytes[i] / samples[i] : i > 0 ? levels[i - 1] : 0;
        return new VoiceMessageAudio("audio/ogg", "ogg", seconds, scale(levels));
    }

    private static int opusSamples(byte[] packet) {
        int toc = packet[0] & 0xFF;
        int config = toc >> 3;
        int perFrame = config < 12 ? new int[]{480, 960, 1920, 2880}[config % 4]
            : config < 16 ? new int[]{480, 960}[config % 2]
            : new int[]{120, 240, 480, 960}[config % 4];
        int frames = switch (toc & 3) {
            case 0 -> 1;
            case 1, 2 -> 2;
            default -> packet.length > 1 ? packet[1] & 0x3F : 0;
        };
        return perFrame * frames;
    }

    private static int points(double seconds) {
        return (int) Math.max(1, Math.min(MAX_POINTS, Math.ceil(seconds * POINTS_PER_SECOND)));
    }

    private static byte[] scale(double[] levels) {
        double max = 0;
        for (double level : levels)
            max = Math.max(max, level);
        byte[] waveform = new byte[levels.length];
        for (int i = 0; max > 0 && i < levels.length; i++)
            waveform[i] = (byte) Math.round(Math.min(levels[i], max) / max * 255);
        return waveform;
    }

    private static boolean matches(byte[] data, int offset, String text) {
        byte[] expected = text.getBytes(StandardCharsets.US_ASCII);
        if (data.length < offset + expected.length)
            return false;
        for (int i = 0; i < expected.length; i++)
            if (data[offset + i] != expected[i])
                return false;
        return true;
    }
}

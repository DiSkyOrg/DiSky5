package net.itsthesky.disky5.api.messages;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class VoiceMessageAudioTest {

    @Test
    void wavDurationAndWaveformFollowTheSamples() {
        short[] samples = new short[8000 * 2];
        Arrays.fill(samples, 0, 8000, (short) 4000);
        Arrays.fill(samples, 8000, samples.length, (short) 16000);

        VoiceMessageAudio voice = VoiceMessageAudio.read(wav(8000, 16, samples));

        assertThat(voice.mimeType()).isEqualTo("audio/wav");
        assertThat(voice.seconds()).isCloseTo(2.0, within(1e-9));
        assertThat(voice.waveform()).hasSize(20);
        assertThat(voice.waveform()[0] & 0xFF).isEqualTo(64);
        assertThat(voice.waveform()[19] & 0xFF).isEqualTo(255);
    }

    @Test
    void longAudioIsCappedAt256Points() {
        assertThat(VoiceMessageAudio.read(wav(8000, 16, new short[8000 * 60])).waveform()).hasSize(256);
    }

    @Test
    void opusDurationComesFromTheLastGranuleMinusThePreSkip() {
        byte[] quiet = opusPacket(10);
        byte[] loud = opusPacket(200);
        ByteArrayOutputStream file = new ByteArrayOutputStream();
        file.writeBytes(page(0, opusHead(312)));
        file.writeBytes(page(0, ascii("OpusTags")));
        file.writeBytes(page(48_000 + 312, quiet, quiet, quiet, quiet, quiet, loud, loud, loud, loud, loud));

        VoiceMessageAudio voice = VoiceMessageAudio.read(file.toByteArray());

        assertThat(voice.mimeType()).isEqualTo("audio/ogg");
        assertThat(voice.seconds()).isCloseTo(1.0, within(1e-9));
        assertThat(voice.waveform()).hasSize(10);
        assertThat(voice.waveform()[9] & 0xFF).isEqualTo(255);
        assertThat(voice.waveform()[0] & 0xFF).isLessThan(30);
    }

    @Test
    void aPacketSpanningSeveralSegmentsIsOnePacket() {
        ByteArrayOutputStream file = new ByteArrayOutputStream();
        file.writeBytes(page(0, opusHead(0)));
        file.writeBytes(page(0, ascii("OpusTags")));
        file.writeBytes(page(960, opusPacket(600)));

        VoiceMessageAudio voice = VoiceMessageAudio.read(file.toByteArray());

        assertThat(voice.seconds()).isCloseTo(0.02, within(1e-9));
        assertThat(voice.waveform()).containsExactly((byte) 255);
    }

    @Test
    void otherFormatsAreRefusedWithAReason() {
        assertThatThrownBy(() -> VoiceMessageAudio.read(ascii("ID3 whatever")))
            .hasMessageContaining("an MP3 file");
        assertThatThrownBy(() -> VoiceMessageAudio.read(page(0, ascii("vorbis, long enough to be a header"))))
            .hasMessageContaining("not Opus");
        assertThatThrownBy(() -> VoiceMessageAudio.read(wav(8000, 16, new short[0])))
            .hasMessageContaining("no readable audio");
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] wav(int rate, int bits, short[] samples) {
        ByteBuffer buffer = ByteBuffer.allocate(44 + samples.length * 2).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(ascii("RIFF")).putInt(36 + samples.length * 2)
            .put(ascii("WAVEfmt ")).putInt(16)
            .putShort((short) 1).putShort((short) 1).putInt(rate).putInt(rate * bits / 8)
            .putShort((short) (bits / 8)).putShort((short) bits)
            .put(ascii("data")).putInt(samples.length * 2);
        for (short sample : samples)
            buffer.putShort(sample);
        return buffer.array();
    }

    private static byte[] opusHead(int preSkip) {
        ByteBuffer buffer = ByteBuffer.allocate(19).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(ascii("OpusHead")).put((byte) 1).put((byte) 1).putShort((short) preSkip);
        return buffer.array();
    }

    /** A CELT packet holding one 20 ms frame. */
    private static byte[] opusPacket(int size) {
        byte[] packet = new byte[size];
        packet[0] = (byte) (31 << 3);
        return packet;
    }

    private static byte[] page(long granule, byte[]... packets) {
        ByteArrayOutputStream segments = new ByteArrayOutputStream();
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        for (byte[] packet : packets) {
            for (int left = packet.length; left >= 0; left -= 255)
                segments.write(Math.min(left, 255));
            body.writeBytes(packet);
        }
        ByteBuffer header = ByteBuffer.allocate(27).order(ByteOrder.LITTLE_ENDIAN);
        header.put(ascii("OggS")).put((byte) 0).put((byte) 0)
            .putLong(granule).putInt(1).putInt(0).putInt(0).put((byte) segments.size());
        ByteArrayOutputStream page = new ByteArrayOutputStream();
        page.writeBytes(header.array());
        page.writeBytes(segments.toByteArray());
        page.writeBytes(body.toByteArray());
        return page.toByteArray();
    }
}

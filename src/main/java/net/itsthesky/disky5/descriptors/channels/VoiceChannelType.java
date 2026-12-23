package net.itsthesky.disky5.descriptors.channels;

import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.requests.restaction.AuditableRestAction;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import org.jetbrains.annotations.Nullable;

@SkriptType(name = "voicechannel", jda = VoiceChannel.class, parent = AudioChannelType.class)
public final class VoiceChannelType {

    @Property("voice status")
    @Documentation(
            name = "Voice Channel Status",
            description = "The custom voice status text currently set on this voice channel.",
            examples = "send \"%voice status of event-channel%\"",
            since = "5.0.0-a1"
    )
    public static String voiceStatus(VoiceChannel channel) {
        return channel.getStatus();
    }

    @Property.Setter(value = "voice status", clearable = true)
    @Documentation(
            name = "Set Voice Channel Status",
            description = {
                "Changes the voice status of a voice channel, 500 characters at most. Delete, reset or set it "
                    + "to an empty text to remove it.",
                "The bot needs 'set voice channel status' when connected to the channel, 'manage channels' "
                    + "otherwise. Use 'await' to wait for Discord and catch its errors."
            },
            examples = {
                "await set voice status of {_channel} to \"Game night\"",
                "delete voice status of {_channel}"
            },
            since = "5.0.0-b3"
    )
    public static AuditableRestAction<Void> setVoiceStatus(VoiceChannel channel, @Nullable String status) {
        return channel.modifyStatus(statusValue(status));
    }

    static String statusValue(@Nullable String status) {
        if (status == null)
            return "";
        if (status.length() > VoiceChannel.MAX_STATUS_LENGTH)
            throw new IllegalArgumentException("a voice status is " + VoiceChannel.MAX_STATUS_LENGTH
                    + " characters at most, this one has " + status.length());
        return status;
    }
}

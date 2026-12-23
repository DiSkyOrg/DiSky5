package net.itsthesky.disky5.core;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.audio.hooks.ConnectionStatus;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.dv8tion.jda.api.managers.AudioManager;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.function.BooleanSupplier;

public final class VoiceConnections {

    // Above JDA's own 10 second connect timeout, so that JDA gets to log why it gave up.
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private VoiceConnections() {}

    public static AudioManager audioManager(Guild guild) {
        if (!guild.getJDA().getGatewayIntents().contains(GatewayIntent.GUILD_VOICE_STATES))
            throw new IllegalStateException("this bot cannot use voice: add 'guild_voice_states' to its intents "
                + "before login");
        return guild.getAudioManager();
    }

    public static @Nullable AudioChannel connectedChannel(Guild guild) {
        GuildVoiceState state = guild.getSelfMember().getVoiceState();
        return state == null ? null : state.getChannel();
    }

    // Blocks until the connection is established: off the main thread only.
    public static void connect(Guild guild, AudioChannel channel) {
        if (DaveSupport.isUnavailable())
            throw new IllegalStateException("cannot connect to a voice channel: the DAVE encryption library "
                + "could not be loaded on this system (see the warning in the console at login)");
        AudioManager audio = audioManager(guild);
        String refusal = refusal(channel, guild.getSelfMember());
        if (refusal != null)
            throw new IllegalStateException(refusal);

        audio.openAudioConnection(channel);
        boolean connected = waitFor(() -> audio.getConnectionStatus() == ConnectionStatus.CONNECTED
            && isIn(guild, channel), TIMEOUT);
        if (!connected)
            throw new IllegalStateException("could not connect to the audio channel '" + channel.getName()
                + "' within " + TIMEOUT.toSeconds() + " seconds (status: " + audio.getConnectionStatus()
                + "); voice needs outgoing UDP, check the console for details");
    }

    public static void disconnect(Guild guild) {
        audioManager(guild).closeAudioConnection();
        if (!waitFor(() -> connectedChannel(guild) == null, TIMEOUT))
            throw new IllegalStateException("the bot did not leave the voice channel of the guild '"
                + guild.getName() + "' within " + TIMEOUT.toSeconds() + " seconds");
    }

    static @Nullable String refusal(AudioChannel channel, Member self) {
        if (!self.hasPermission(channel, Permission.VIEW_CHANNEL, Permission.VOICE_CONNECT))
            return "the bot needs the View Channel and Connect permissions on the audio channel '"
                + channel.getName() + "'";
        int limit = channel.getUserLimit();
        if (limit > 0 && channel.getMembers().size() >= limit && !channel.getMembers().contains(self)
                && !self.hasPermission(channel, Permission.VOICE_MOVE_OTHERS))
            return "the audio channel '" + channel.getName() + "' is full (" + channel.getMembers().size() + "/"
                + limit + "); free a slot or give the bot the Move Members permission";
        return null;
    }

    static boolean waitFor(BooleanSupplier done, Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (!done.getAsBoolean()) {
            if (System.nanoTime() > deadline)
                return false;
            try {
                Thread.sleep(50);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return true;
    }

    private static boolean isIn(Guild guild, AudioChannel channel) {
        AudioChannel current = connectedChannel(guild);
        return current != null && current.getIdLong() == channel.getIdLong();
    }
}

package net.itsthesky.disky5.elements.expressions.voice;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.lang.ExpressionType;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.itsthesky.disky5.api.syntax.ManualSyntax;
import net.itsthesky.disky5.core.VoiceConnections;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Name("Connected Voice Channel")
@Description({
    "The voice or stage channel the bot is currently in, in a guild. Nothing when it is in none.",
    "It reads the cache (the 'guild_voice_states' intent, enabled by default), no 'await' is needed."
})
@Examples({
    "set {_channel} to connected voice channel of event-guild",
    "if connected voice channel of event-guild is set:"
})
@Since("5.0.0-b3")
public final class ExprConnectedChannel extends SimplePropertyExpression<Guild, AudioChannel> {

    public static void register() {
        ManualSyntax.expression(ExprConnectedChannel.class, AudioChannel.class, false, ExpressionType.PROPERTY,
            "[the] [discord] connected (voice|audio) channel of [the] [guild] %guilds%",
            "%guilds%'[s] [discord] connected (voice|audio) channel");
    }

    @Override
    public @Nullable AudioChannel convert(Guild guild) {
        return VoiceConnections.connectedChannel(guild);
    }

    @Override
    protected @NotNull String getPropertyName() {
        return "connected voice channel";
    }

    @Override
    public @NotNull Class<? extends AudioChannel> getReturnType() {
        return AudioChannel.class;
    }
}

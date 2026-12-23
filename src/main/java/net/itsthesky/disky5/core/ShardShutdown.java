package net.itsthesky.disky5.core;

import net.dv8tion.jda.api.JDA;

import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

public final class ShardShutdown {

    private ShardShutdown() {}

    /** Waits, within one budget for all of them, for shards already asked to shut down. Returns how many were forced. */
    public static int await(Collection<JDA> shards, Duration timeout) {
        if (timeout.isZero())
            return 0;
        long start = System.nanoTime();
        long deadline = start + timeout.toNanos();
        int forced = 0;
        for (JDA shard : shards) {
            // Never 0: JDA reads it as "wait forever".
            long left = Math.max(1, TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime()));
            try {
                if (!shard.awaitShutdown(left, TimeUnit.MILLISECONDS)) {
                    shard.shutdownNow();
                    forced++;
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        DiSkyConfig.debug("waited " + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)
            + " ms for " + shards.size() + " shard(s) to shut down");
        return forced;
    }
}

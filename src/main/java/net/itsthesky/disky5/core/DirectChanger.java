package net.itsthesky.disky5.core;

import ch.njol.skript.classes.Changer;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public final class DirectChanger<T> implements Changer<T> {

    private final BiConsumer<T, Object> adder;

    public DirectChanger(BiConsumer<T, Object> adder) {
        this.adder = adder;
    }

    // Object, not the accepted types: Skript drops a value of any other type without a word, whereas the
    // adder refuses it with a readable error.
    @Override
    public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
        return mode == ChangeMode.ADD ? new Class[]{Object[].class} : null;
    }

    @Override
    public void change(T[] what, Object @Nullable [] delta, ChangeMode mode) {
        if (mode != ChangeMode.ADD || delta == null)
            return;
        for (T target : what)
            for (Object value : delta)
                try {
                    adder.accept(target, value);
                } catch (Throwable t) {
                    DiSkyRuntimeHandler.error(t);
                }
    }
}

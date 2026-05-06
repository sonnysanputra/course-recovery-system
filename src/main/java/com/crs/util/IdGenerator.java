package com.crs.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Per-prefix monotonic counter — produces ids like {@code U001}, {@code S042}.
 *
 * <p>Used by services that need to mint synthetic ids when creating new entities.
 * Thread-safe via {@link AtomicInteger}.
 */
public final class IdGenerator {

    private final String prefix;
    private final int width;
    private final AtomicInteger counter;

    public IdGenerator(String prefix, int width, int startingValue) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("prefix must not be blank");
        }
        if (width < 1 || width > 9) {
            throw new IllegalArgumentException("width must be 1..9, got " + width);
        }
        this.prefix = prefix;
        this.width = width;
        this.counter = new AtomicInteger(Math.max(startingValue, 0));
    }

    /** @return the next id in the sequence (e.g. {@code U001}). */
    public String next() {
        int n = counter.incrementAndGet();
        return prefix + String.format("%0" + width + "d", n);
    }

    /** Reset the counter to {@code value} so the next call returns {@code value + 1}. */
    public void resetTo(int value) {
        counter.set(Math.max(value, 0));
    }

    public int currentValue() {
        return counter.get();
    }
}

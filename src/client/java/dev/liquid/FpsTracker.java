package dev.liquid;

public final class FpsTracker {
    private final int[] samples = new int[100];
    private int count, cursor;

    public void sample(int fps) {
        samples[cursor] = Math.max(0, fps);
        cursor = (cursor + 1) % samples.length;
        if (count < samples.length) count++;
    }

    public void clear() { count = 0; cursor = 0; }
    public int count() { return count; }
    public int oldest(int index) {
        if (index < 0 || index >= count) return 0;
        return samples[(cursor - count + index + samples.length) % samples.length];
    }
    public int current() { return count == 0 ? 0 : samples[(cursor + samples.length - 1) % samples.length]; }
    public int average() {
        if (count == 0) return 0;
        long sum = 0;
        for (int i = 0; i < count; i++) sum += oldest(i);
        return (int) Math.round((double) sum / count);
    }
    public int min() {
        if (count == 0) return 0;
        int value = Integer.MAX_VALUE;
        for (int i = 0; i < count; i++) value = Math.min(value, oldest(i));
        return value;
    }
    public int max() {
        int value = 0;
        for (int i = 0; i < count; i++) value = Math.max(value, oldest(i));
        return value;
    }
}

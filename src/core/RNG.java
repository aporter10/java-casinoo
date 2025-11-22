package core;

import java.util.Random;

public class RNG {
    private final Random rand = new Random();

    public void setSeed(long seed) { rand.setSeed(seed); }

    public int nextInt(int bound) { return rand.nextInt(bound); } // 0..bound-1

    // NEW: inclusive range helper
    public int nextIntInclusive(int min, int max) {
        if (min > max) throw new IllegalArgumentException("min > max");
        return min + rand.nextInt(max - min + 1);
    }

    public boolean nextBoolean() { return rand.nextBoolean(); }
    public double nextDouble() { return rand.nextDouble(); }
}

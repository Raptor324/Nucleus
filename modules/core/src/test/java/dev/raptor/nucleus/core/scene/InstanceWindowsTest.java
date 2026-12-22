// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.core.scene;

import java.util.BitSet;
import java.util.Random;

/** Run with -ea. No Minecraft classes or GL context required. */
public final class InstanceWindowsTest {
    public static void main(String[] args) {
        if (!InstanceWindowsTest.class.desiredAssertionStatus()) throw new IllegalStateException("Use -ea");
        InstanceWindows arena = new InstanceWindows();
        for (int i = 0; i < 5; i++) assert arena.grow(-1, 0, 8) == i * 8;
        arena.release(8, 8);
        arena.release(24, 8);
        arena.release(16, 8);
        assert arena.grow(0, 8, 13) == 0;
        assert arena.grow(-1, 0, 19) == 13;
        assert arena.grow(32, 8, 10) == 32;
        assert arena.end() == 42;
        arena.release(13, 19);
        arena.release(32, 10);
        assert arena.end() == 13;
        arena.clear();

        Random random = new Random(421);
        int[] bases = new int[128], sizes = new int[128];
        BitSet used = new BitSet();
        for (int i = 0; i < 100_000; i++) {
            int k = random.nextInt(bases.length);
            int oldSize = sizes[k], base = bases[k];
            used.clear(base, base + oldSize);
            if (oldSize > 0 && random.nextBoolean()) {
                arena.release(base, oldSize);
                sizes[k] = 0;
            } else {
                int size = oldSize + 1 + random.nextInt(64);
                int start = arena.grow(oldSize == 0 ? -1 : base, oldSize, size);
                int next = used.nextSetBit(start);
                assert next < 0 || next >= start + size : "overlap at " + i;
                used.set(start, start + size);
                bases[k] = start;
                sizes[k] = size;
            }
            assert used.length() == arena.end() : "untrimmed tail at " + i;
        }
        for (int k = 0; k < sizes.length; k++) if (sizes[k] > 0) arena.release(bases[k], sizes[k]);
        assert arena.end() == 0;
        System.out.println("InstanceWindows: 100000 operations OK");
    }
}

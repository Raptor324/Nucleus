// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.core.scene;

import java.util.ArrayList;

/** Sorted, coalesced free ranges in instance records. Owned by the render thread. */
public final class InstanceWindows {
    private static final class Hole {
        int base, size;

        Hole(int base, int size) {
            this.base = base;
            this.size = size;
        }
    }

    private final ArrayList<Hole> holes = new ArrayList<>();
    private int end;

    public int end() {
        return end;
    }

    public void clear() {
        holes.clear();
        end = 0;
    }

    public void release(int base, int size) {
        if (base < 0 || size <= 0 || base > end - size) throw new IllegalArgumentException();
        int i = 0;
        while (i < holes.size() && holes.get(i).base < base) i++;
        Hole left = i == 0 ? null : holes.get(i - 1);
        Hole right = i == holes.size() ? null : holes.get(i);
        if ((left != null && left.base + left.size > base) || (right != null && base + size > right.base)) {
            throw new IllegalStateException("Overlapping instance window release");
        }
        if (right != null && base + size == right.base) {
            size += right.size;
            holes.remove(i);
        }
        if (left != null && left.base + left.size == base) {
            base = left.base;
            size += left.size;
            holes.remove(--i);
        }
        if (base + size == end) end = base;
        else holes.add(i, new Hole(base, size));
    }

    /** Prefer extending the existing range, then best fit, then the tail. */
    public int grow(int base, int oldSize, int size) {
        if (size <= oldSize || oldSize < 0) throw new IllegalArgumentException();
        if (oldSize > 0) {
            if (base + oldSize == end) {
                end = Math.addExact(base, size);
                return base;
            }
            for (int i = 0; i < holes.size(); i++) {
                Hole h = holes.get(i);
                if (h.base == base + oldSize && h.size >= size - oldSize) {
                    consume(i, size - oldSize);
                    return base;
                }
            }
            release(base, oldSize);
        }
        int best = -1;
        for (int i = 0; i < holes.size(); i++) {
            int available = holes.get(i).size;
            if (available >= size && (best < 0 || available < holes.get(best).size)) {
                best = i;
                if (available == size) break;
            }
        }
        if (best >= 0) return consume(best, size);
        int start = end;
        end = Math.addExact(end, size);
        return start;
    }

    private int consume(int index, int size) {
        Hole h = holes.get(index);
        int base = h.base;
        h.base += size;
        h.size -= size;
        if (h.size == 0) holes.remove(index);
        return base;
    }
}

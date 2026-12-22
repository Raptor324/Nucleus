// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

/** Two mesh-space half spaces. Unused planes are zero. */
@FunctionalInterface
public interface ClipPlanes<T> {
    void write(T object, float[] twoVec4);
}

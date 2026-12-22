// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

/** Writes world-space min XYZ then max XYZ into a caller-owned array. */
@FunctionalInterface
public interface NucleusBoundsProvider<T> {
    void bounds(T object, double[] minMax);
}

// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

@FunctionalInterface
public interface DynamicLightEmitter<T> {
    void emit(T object, Sink sink);

    interface Sink {
        void light(double x, double y, double z, float radius, int rgb);
    }
}

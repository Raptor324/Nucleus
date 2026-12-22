// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

/** Returns the dirty fields for a retained object since its last submitted revision. */
@FunctionalInterface
public interface NucleusDynamicState<T> {
    int dirtyMask(T object, long previousRevision);
}

// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

/** Read on the render thread. Hosts own persistence and change notifications. */
public interface NucleusConfig {
    boolean instancingEnabled();
    int maxInstances();
    double renderDistanceBlocks();
}

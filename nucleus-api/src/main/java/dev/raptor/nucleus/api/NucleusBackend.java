// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

/** Platform-independent frame entry point. Backends own GPU allocations. */
public interface NucleusBackend extends AutoCloseable {
    void beginFrame(long frameId);
    void submit(String meshId, String materialId, java.nio.ByteBuffer records, int strideBytes);
    void endFrame();
    @Override void close();
}

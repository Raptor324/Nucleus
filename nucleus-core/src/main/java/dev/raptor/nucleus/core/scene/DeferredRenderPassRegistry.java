// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.core.scene;

import dev.raptor.nucleus.api.DeferredRenderPass;
import dev.raptor.nucleus.api.FramePhase;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Objects;

/** Render-thread registry. Register outside frame dispatch. Remove listeners on host unload. */
public final class DeferredRenderPassRegistry {
    private final EnumMap<FramePhase, LinkedHashSet<DeferredRenderPass>> phases =
            new EnumMap<>(FramePhase.class);

    public DeferredRenderPassRegistry() {
        for (FramePhase phase : FramePhase.values()) phases.put(phase, new LinkedHashSet<>());
    }

    public AutoCloseable register(FramePhase phase, DeferredRenderPass pass) {
        LinkedHashSet<DeferredRenderPass> passes = phases.get(phase);
        if (!passes.add(Objects.requireNonNull(pass))) throw new IllegalArgumentException("Duplicate pass");
        return new AutoCloseable() {
            private boolean closed;
            public void close() {
                if (!closed) passes.remove(pass);
                closed = true;
            }
        };
    }

    public void present(FramePhase phase) {
        try {
            for (DeferredRenderPass pass : phases.get(phase)) pass.present();
        } finally {
            clear(phase);
        }
    }

    public void clear(FramePhase phase) {
        RuntimeException failure = null;
        for (DeferredRenderPass pass : phases.get(phase)) {
            try {
                pass.clear();
            } catch (RuntimeException ex) {
                if (failure == null) failure = ex;
                else if (ex != failure) failure.addSuppressed(ex);
            }
        }
        if (failure != null) throw failure;
    }
}

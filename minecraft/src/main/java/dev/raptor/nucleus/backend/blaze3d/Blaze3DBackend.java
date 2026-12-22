// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.backend.blaze3d;

import dev.raptor.nucleus.api.NucleusBackend;
import java.util.Optional;

/** 26.3 placeholder. An absent backend lets the host keep its own renderer. */
public final class Blaze3DBackend {
    private Blaze3DBackend() {}

    public static Optional<NucleusBackend> tryCreate() {
        return Optional.empty();
    }
}

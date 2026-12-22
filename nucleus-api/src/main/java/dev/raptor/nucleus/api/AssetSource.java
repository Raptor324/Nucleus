// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

import java.io.IOException;
import java.io.InputStream;

/** Resource identifier format is namespace:path. The caller closes each stream. */
@FunctionalInterface
public interface AssetSource {
    InputStream open(String id) throws IOException;
}

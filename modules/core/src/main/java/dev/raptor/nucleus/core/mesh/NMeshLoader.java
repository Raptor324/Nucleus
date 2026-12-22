// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.core.mesh;

import dev.raptor.nucleus.api.AssetSource;
import dev.raptor.nucleus.api.mesh.NMeshData;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** One loader per resource manager. Invalidate it on resource reload. */
public final class NMeshLoader {
    private final AssetSource assets;
    private final Map<String, NMeshData> cache = new HashMap<>();

    public NMeshLoader(AssetSource assets) {
        this.assets = Objects.requireNonNull(assets);
    }

    public synchronized NMeshData load(String id) throws IOException {
        String path = id.endsWith(".obj") ? id.substring(0, id.length() - 4) + ".nmesh" : id;
        NMeshData mesh = cache.get(path);
        if (mesh == null) {
            try (InputStream input = assets.open(path)) {
                if (input == null) throw new java.io.FileNotFoundException(path);
                mesh = NMeshData.read(path, input);
            }
            cache.put(path, mesh);
        }
        return mesh;
    }

    public synchronized void clearCache() {
        cache.clear();
    }
}

// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.core;

import dev.raptor.nucleus.api.*;
import dev.raptor.nucleus.core.math.HalfFloat;
import dev.raptor.nucleus.api.mesh.NMeshData;
import dev.raptor.nucleus.core.mesh.NMeshLoader;
import dev.raptor.nucleus.core.scene.*;
import java.util.Arrays;
import java.util.Collections;
import java.io.ByteArrayInputStream;

public final class CoreTest {
    public static void main(String[] args) throws Exception {
        try (java.io.InputStream in = new java.io.FileInputStream(args[0])) {
            NMeshData compiled = NMeshData.read("demo:models/test", in);
            assert compiled.subMeshes().size() == 1;
            NMeshData.SubMesh first = compiled.subMeshes().get(0);
            assert first.indexCount() == 3 && first.vertexCount == 3;
            assert first.objectName.equals("sample");
            assert first.mapKdTexture.equals("demo:plain");
        }
        for (int i = 0; i < 65536; i++) {
            if ((i & 0x7fff) <= 0x7c00) assert HalfFloat.pack(HalfFloat.unpack(i)) == i;
        }
        InstanceSlotAllocator slots = new InstanceSlotAllocator(8, 64);
        int slot = slots.allocateSlot(123L);
        assert slots.getSlot(123L) == slot;
        slots.freeSlot(123L);
        assert slots.allocateSlot(456L) == slot;

        NMeshData.SubMesh part = new NMeshData.SubMesh("triangle", "g", "mat", "diffuse",
                1,1,1,0,0,0,0,0,0,1,1,0,3, new float[]{0,0,0, 1,0,0, 0,1,0},
                new int[]{0,0,0}, new float[]{0,0, 1,0, 0,0.1234567f}, new short[]{0,1,2}, null);
        char[] chars = new char[32767];
        Arrays.fill(chars, '\u00e9');
        String prefix = new String(chars);
        for (String name : new String[]{prefix + "x", prefix + "\u00e9"}) {
            var named = new NMeshData.SubMesh(name, "g", "mat", "diffuse",
                    1,1,1,0,0,0,0,0,0,1,1,0,3, part.positions,
                    new int[]{0,0,0}, part.uvs, new short[]{0,1,2}, null);
            try {
                byte[] encoded = new NMeshData("example:boundary", Collections.singletonList(named)).toByteArray();
                assert name.endsWith("x");
                assert NMeshData.read("example:boundary", new ByteArrayInputStream(encoded))
                        .subMeshes().get(0).objectName.equals(name);
            } catch (IllegalArgumentException ex) {
                assert !name.endsWith("x") && ex.getMessage().contains("65535") : ex;
            }
        }
        byte[] bytes = new NMeshData("example:triangle", Collections.singletonList(part)).toByteArray();
        NMeshData mesh = NMeshData.read("example:triangle", new ByteArrayInputStream(bytes));
        assert Arrays.equals(mesh.subMeshes().get(0).uvs, part.uvs);
        assert Arrays.equals(bytes, mesh.toByteArray());

        NMeshLoader loader = new NMeshLoader(id -> new ByteArrayInputStream(bytes));
        NMeshData loaded = loader.load("demo:triangle.obj");
        assert loaded == loader.load("demo:triangle.nmesh");
        loader.clearCache();
        assert loaded != loader.load("demo:triangle.nmesh");

        DeferredRenderPassRegistry registry = new DeferredRenderPassRegistry();
        int[] calls = new int[2];
        FramePhase phase = FramePhase.AFTER_BLOCK_ENTITIES;
        AutoCloseable handle = registry.register(phase, new DeferredRenderPass() {
            public void present() { calls[0]++; throw new IllegalStateException("test"); }
            public void clear() { calls[1]++; }
        });
        try {
            registry.present(phase);
            throw new AssertionError();
        } catch (IllegalStateException expected) {
            assert calls[0] == 1 && calls[1] == 1;
        }
        handle.close();
        registry.present(phase);
        assert calls[1] == 1;
        System.out.println("Core contracts OK");
    }
}

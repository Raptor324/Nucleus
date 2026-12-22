// SPDX-License-Identifier: LGPL-3.0-only
import dev.raptor.nucleus.core.CoreTest;
import dev.raptor.nucleus.core.scene.InstanceWindowsTest;
import dev.raptor.nucleus.platform.RuntimeTarget;
import java.io.DataInputStream;
import java.util.jar.JarFile;
import java.util.jar.JarEntry;
import java.util.Enumeration;

public final class RuntimeChecks {
    public static void main(String[] args) throws Exception {
        int runtime = Integer.parseInt(args[1]);
        String version = System.getProperty("java.specification.version");
        assert version.equals(runtime == 8 ? "1.8" : args[1]) : version;
        String backend = runtime == 25 ? "blaze3d" : "gl";
        new dev.raptor.nucleus.platform.PlatformLogger().info("Nucleus runtime check");
        if (runtime == 8) {
            assert RuntimeTarget.class.getClassLoader().getResource("org/slf4j/Logger.class") == null;
        }
        RuntimeTarget target = RuntimeTarget.current();
        assert target.equals(new RuntimeTarget(backend, runtime != 25)) : target;
        assert target.toString().contains(backend);
        assert target.hashCode() == RuntimeTarget.current().hashCode();

        var location = RuntimeTarget.class.getProtectionDomain().getCodeSource().getLocation();
        for (Class<?> type : new Class<?>[]{dev.raptor.nucleus.api.mesh.NMeshData.class,
                dev.raptor.nucleus.core.mesh.NMeshLoader.class}) {
            assert type.getProtectionDomain().getCodeSource().getLocation().equals(location) : type;
        }
        try (JarFile jar = new JarFile(new java.io.File(location.toURI()))) {
            for (String file : new String[]{"LICENSE", "COPYING", "NOTICE.md", "THIRD_PARTY_NOTICES"}) {
                assert jar.getEntry("META-INF/" + file) != null : file;
            }
            assert (jar.getEntry("dev/raptor/nucleus/compat/iris/IrisPacks.class") != null) == (runtime < 25);
            assert (jar.getEntry("dev/raptor/nucleus/backend/blaze3d/Blaze3DBackend.class") != null) == (runtime == 25);
            assert (jar.getEntry("assets/nucleus/shaders/cull/nucleus_cull.comp") != null) == (runtime < 25);
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!name.endsWith(".class")) continue;
                try (DataInputStream bytes = new DataInputStream(jar.getInputStream(entry))) {
                    assert bytes.readInt() == 0xcafebabe;
                    assert bytes.readUnsignedShort() == 0;
                    int major = bytes.readUnsignedShort();
                    assert name.contains("/internal/") ? major <= runtime + 44 : major == runtime + 44 : name;
                }
                Class.forName(name.substring(0, name.length() - 6).replace('/', '.'), false,
                        RuntimeTarget.class.getClassLoader());
            }
        }
        CoreTest.main(args);
        InstanceWindowsTest.main(args);
        System.out.println("Verified " + args[2] + " on Java " + version + " (" + backend + ")");
    }
}

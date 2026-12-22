// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.compat.iris;

import java.lang.reflect.Method;
import java.util.Optional;

/** Iris and Oculus expose the pack through static methods on Iris. No hard mod dependency. */
public final class IrisPacks {
    private final Method pack, name;

    private IrisPacks(Class<?> iris) throws NoSuchMethodException {
        pack = iris.getMethod("getCurrentPack");
        name = iris.getMethod("getCurrentPackName");
    }

    public static Optional<IrisPacks> discover(ClassLoader loader) {
        for (String id : new String[]{"net.irisshaders.iris.Iris", "net.coderbot.iris.Iris"}) {
            try {
                return Optional.of(new IrisPacks(Class.forName(id, false, loader)));
            } catch (ClassNotFoundException | NoSuchMethodException unavailable) {
                // Optional dependency or unsupported API.
            }
        }
        return Optional.empty();
    }

    public Optional<String> currentName() throws ReflectiveOperationException {
        if (!((Optional<?>) pack.invoke(null)).isPresent()) return Optional.empty();
        return Optional.ofNullable((String) name.invoke(null));
    }
}

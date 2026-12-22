// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.platform;

/** The build selects the backend before distribution. No optional loader lookup at startup. */
public record RuntimeTarget(String backend, boolean available) {
    public static RuntimeTarget current() {
        //? if >=26.3 {
        /*return new RuntimeTarget("blaze3d", dev.raptor.nucleus.backend.blaze3d.Blaze3DBackend.tryCreate().isPresent());
        *///?} else {
        return new RuntimeTarget("gl", true);
        //?}
    }
}

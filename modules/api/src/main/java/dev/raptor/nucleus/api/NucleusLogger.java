// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.api;

public interface NucleusLogger {
    void info(String message);
    void warn(String message);
    void error(String message, Throwable failure);
}

// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.core;

import dev.raptor.nucleus.api.NucleusLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Slf4jNucleusLogger implements NucleusLogger {
    private final Logger logger = LoggerFactory.getLogger("Nucleus");

    public void info(String message) { logger.info(message); }
    public void warn(String message) { logger.warn(message); }
    public void error(String message, Throwable error) { logger.error(message, error); }
}

// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.platform;

import dev.raptor.nucleus.api.NucleusLogger;
//? if <1.20.1 {
/*import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
*///?} else {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?}

public final class PlatformLogger implements NucleusLogger {
    //? if <1.20.1 {
    /*private final Logger logger = LogManager.getLogger("Nucleus");
    *///?} else {
    private final Logger logger = LoggerFactory.getLogger("Nucleus");
    //?}

    public void info(String message) { logger.info(message); }
    public void warn(String message) { logger.warn(message); }
    public void error(String message, Throwable error) { logger.error(message, error); }
}

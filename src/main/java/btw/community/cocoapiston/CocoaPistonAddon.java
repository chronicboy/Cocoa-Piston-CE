package btw.community.cocoapiston;

import api.BTWAddon;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CocoaPistonAddon extends BTWAddon {
    private static final Logger LOGGER = LogManager.getLogger("Cocoa Piston CE");

    @Override
    public void initialize() {
        LOGGER.info("Cocoa Piston CE Initialized");
    }
}

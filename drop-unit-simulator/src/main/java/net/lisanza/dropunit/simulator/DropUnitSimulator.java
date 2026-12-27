package net.lisanza.dropunit.simulator;

import net.lisanza.dropunit.server.DropUnitApplication;
import net.lisanza.dropunit.server.config.DropUnitConfiguration;

public class DropUnitSimulator extends DropUnitApplication<DropUnitConfiguration> {

    public static void main(String[] args) throws Exception {
        // Start the application
        new DropUnitApplication().run(args);
    }
}

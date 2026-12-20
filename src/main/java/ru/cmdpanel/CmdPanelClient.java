package ru.cmdpanel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CmdPanelClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("cmdpanel");

    @Override
    public void onInitializeClient() {
        Config.load();
        Lang.load();
        ClientTickEvents.END_CLIENT_TICK.register(Hotkeys::tick);
    }
}

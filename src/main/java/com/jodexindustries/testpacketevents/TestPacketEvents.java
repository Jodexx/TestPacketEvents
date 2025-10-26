/*
 * © 2025 Jodexx. All rights reserved.
 */

package com.jodexindustries.testpacketevents;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class TestPacketEvents extends JavaPlugin {

    @Override
    public void onLoad() {
        PacketEvents.getAPI().getEventManager().registerListener(
                new PacketEventsListener(this), PacketListenerPriority.NORMAL);
    }
}

/*
 * © 2025 Jodexx. All rights reserved.
 */

package com.jodexindustries.testpacketevents;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Server;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.logging.Level;

public record PacketEventsListener(Plugin plugin) implements PacketListener {

    private static final List<Equipment> EQUIPMENT = EquipmentUtil.withItemStacks(
            ItemStack.of(Material.LEATHER_HELMET),
            ItemStack.of(Material.LEATHER_CHESTPLATE),
            ItemStack.of(Material.LEATHER_LEGGINGS),
            ItemStack.of(Material.LEATHER_BOOTS)
    );

    @Override
    public void onPacketSend(@NotNull PacketSendEvent event) {
        PacketTypeCommon packetCommon = event.getPacketType();

        if (!(packetCommon instanceof Server type)) return;

        if (type != Server.SPAWN_ENTITY && type != Server.ENTITY_EQUIPMENT) {
            return;
        }

        int entityId = getEntityId(packetCommon, event);

        if (entityId == -1) return;

        Player player = event.getPlayer();

        Entity entity = SpigotConversionUtil.getEntityById(player.getWorld(), entityId);
        if (entity == null || entity.getType() != EntityType.PLAYER) return;

        if (type == Server.ENTITY_EQUIPMENT) {
            Object buffer = createBuffer(event);
            event.setByteBuf(buffer);
        } else {
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> event.getUser().sendPacket(createPacket(entityId)));
        }
    }

    private int getEntityId(@NotNull PacketTypeCommon common, @NotNull PacketSendEvent event) {
        Class<? extends PacketWrapper<?>> wrapperClass = common.getWrapperClass();
        if (wrapperClass == null) return -1;

        try {
            Constructor<? extends PacketWrapper<?>> constructor = wrapperClass.getDeclaredConstructor(PacketSendEvent.class);

            PacketWrapper<?> packetWrapper = constructor.newInstance(event);

            Method getEntityId = wrapperClass.getDeclaredMethod("getEntityId");
            return (int) getEntityId.invoke(packetWrapper);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Error with getting entity id", e);
            return -1;
        }
    }

    private @NotNull WrapperPlayServerEntityEquipment createPacket(int entityId) {
        return new WrapperPlayServerEntityEquipment(entityId, EQUIPMENT);
    }

    private Object createBuffer(PacketSendEvent event) {
        WrapperPlayServerEntityEquipment wrapper = new WrapperPlayServerEntityEquipment(event);
        wrapper.setEquipment(EQUIPMENT);
        wrapper.write();

        return wrapper.buffer;
    }
}

package com.padawan.radiuspickaxe;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PickaxeListener implements Listener {

    private final RadiusPickaxePlugin plugin;
    private final Map<UUID, BlockFace> lastClickedFace = new HashMap<>();
    private final Set<UUID> breakingPlayers = new HashSet<>();

    public PickaxeListener(RadiusPickaxePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            lastClickedFace.put(event.getPlayer().getUniqueId(), event.getBlockFace());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (breakingPlayers.contains(uuid)) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool.getType().isAir() || !tool.hasItemMeta()) {
            return;
        }

        var container = tool.getItemMeta().getPersistentDataContainer();
        if (!container.has(plugin.getPickaxeKey(), PersistentDataType.BYTE)) {
            return;
        }

        BlockFace face = lastClickedFace.getOrDefault(uuid, BlockFace.UP);
        Block centerBlock = event.getBlock();

        breakingPlayers.add(uuid);
        try {
            break3x3(player, centerBlock, face);
        } finally {
            breakingPlayers.remove(uuid);
        }
    }

    private void break3x3(Player player, Block center, BlockFace face) {
        int cx = center.getX();
        int cy = center.getY();
        int cz = center.getZ();

        int xMin = -1, xMax = 1;
        int yMin = -1, yMax = 1;
        int zMin = -1, zMax = 1;

        if (face == BlockFace.UP || face == BlockFace.DOWN) {
            yMin = 0;
            yMax = 0;
        } else if (face == BlockFace.NORTH || face == BlockFace.SOUTH) {
            zMin = 0;
            zMax = 0;
        } else if (face == BlockFace.EAST || face == BlockFace.WEST) {
            xMin = 0;
            xMax = 0;
        }

        for (int dx = xMin; dx <= xMax; dx++) {
            for (int dy = yMin; dy <= yMax; dy++) {
                for (int dz = zMin; dz <= zMax; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }

                    Block b = center.getWorld().getBlockAt(cx + dx, cy + dy, cz + dz);
                    if (b.getType().isAir() || b.getType().getHardness() < 0.0f) {
                        continue;
                    }

                    BlockBreakEvent breakEvent = new BlockBreakEvent(b, player);
                    plugin.getServer().getPluginManager().callEvent(breakEvent);

                    if (!breakEvent.isCancelled()) {
                        player.breakBlock(b);
                    }
                }
            }
        }
    }
}

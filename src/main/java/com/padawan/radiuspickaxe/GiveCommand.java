package com.padawan.radiuspickaxe;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import java.util.List;

public final class GiveCommand implements CommandExecutor {

    private final RadiusPickaxePlugin plugin;

    public GiveCommand(RadiusPickaxePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        ItemStack pickaxe = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = pickaxe.getItemMeta();

        if (meta != null) {
            meta.displayName(MiniMessage.miniMessage().deserialize("<gold><bold>3x3 Radius-Spitzhacke"));
            meta.lore(List.of(
                    MiniMessage.miniMessage().deserialize("<gray>Baut Blöcke in einem"),
                    MiniMessage.miniMessage().deserialize("<yellow>3x3 Radius <gray>ab.")
            ));
            meta.getPersistentDataContainer().set(plugin.getPickaxeKey(), PersistentDataType.BYTE, (byte) 1);
            pickaxe.setItemMeta(meta);
        }

        player.getInventory().addItem(pickaxe);
        player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Du hast eine 3x3 Radius-Spitzhacke erhalten!"));
        return true;
    }
}

package org.l1fe.l1feHunt;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class HuntCommand implements CommandExecutor {

    private Main main;

    public HuntCommand(Main main) {
        this.main = main;
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {

        List<String> lore = new ArrayList<>();
        lore.add("LEFT CLICK: Select Player");
        lore.add("RIGHT CLICK: Update Compass");


        if (commandSender instanceof Player) {
            Player player = (Player) commandSender;
            ItemStack compass = new ItemStack(Material.COMPASS);
            CompassMeta compassMeta = (CompassMeta) compass.getItemMeta();
            compassMeta.setEnchantmentGlintOverride(true);
            compassMeta.setDisplayName(ChatColor.GREEN.toString() + ChatColor.BOLD + "Player Tracker");
            compassMeta.setLore(lore);
            compass.setItemMeta(compassMeta);
            player.getInventory().addItem(compass);

            if (args.length > 0) {
                Player firstTracked = Bukkit.getPlayerExact(args[0]);
                main.getPlayerTracking().put(player.getUniqueId(), firstTracked.getUniqueId());
                player.sendMessage(ChatColor.WHITE.toString() + ChatColor.BOLD + "Now tracking " + ChatColor.GREEN + firstTracked.getName());
            }

        }






        return false;
    }
}

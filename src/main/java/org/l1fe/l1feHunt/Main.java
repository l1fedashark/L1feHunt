package org.l1fe.l1feHunt;

import org.bukkit.*;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class Main extends JavaPlugin implements Listener {

    List<Player> onlinePlayers = new ArrayList<>();
    private Map<UUID, Location> lastPortalLocation = new HashMap<>();
    private Map<UUID, UUID> playerTracking = new HashMap<>();

    @Override
    public void onEnable() {
        // Plugin startup logic
        Bukkit.getPluginManager().registerEvents(this, this);
        getCommand("hunt").setExecutor(new HuntCommand(this));


    }

    public Map getPlayerTracking() {
        return playerTracking;
    }

    private Map<UUID, Integer> guiPage = new HashMap<>();

    private void openPlayerSelect(Player player) {
        Inventory allPlayers = Bukkit.createInventory(null, 27, ChatColor.BLACK.toString() + "Select Player to Track");

        ItemStack blueGlass = new ItemStack(Material.BLUE_STAINED_GLASS_PANE);
        ItemMeta glassMeta = blueGlass.getItemMeta();
        glassMeta.setDisplayName(" ");
        blueGlass.setItemMeta(glassMeta);

        ItemStack previous = new ItemStack(Material.ARROW);
        ItemMeta previousMeta = previous.getItemMeta();
        previousMeta.setDisplayName(ChatColor.BLUE.toString() + ChatColor.BOLD + "Previous Page");
        previous.setItemMeta(previousMeta);

        ItemStack next = new ItemStack(Material.ARROW);
        ItemMeta nextMeta = next.getItemMeta();
        nextMeta.setDisplayName(ChatColor.BLUE.toString() + ChatColor.BOLD + "Next Page");
        next.setItemMeta(nextMeta);



        for (int slot = 0; slot < 9; slot++) {
            allPlayers.setItem(slot, blueGlass);
        }

        allPlayers.setItem(9, blueGlass);
        allPlayers.setItem(17, blueGlass);

        for (int slot = 18; slot < 27; slot++) {
            allPlayers.setItem(slot, blueGlass);
        }

        int page = guiPage.getOrDefault(player.getUniqueId(), 0);

        int total = 10;
        int start = page * 7;
        int end = Math.min(start + 7, onlinePlayers.size());


        for (int i = start; i < end; i++) {
            Player allOnline = onlinePlayers.get(i);
            if (allOnline.equals(player)) {
                continue;
            }

            ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta playerHeadMeta = (SkullMeta) playerHead.getItemMeta();
            playerHeadMeta.setOwningPlayer(Bukkit.getOfflinePlayer(allOnline.getName()));
            playerHead.setItemMeta(playerHeadMeta);

            allPlayers.setItem(total++, playerHead);
        }

        if (page > 0) {
            allPlayers.setItem(19, previous);
        }

        if (end < onlinePlayers.size()) {
            allPlayers.setItem(25, next);
        }




        player.openInventory(allPlayers);
    }


    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        onlinePlayers.add(player);

    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player player = e.getPlayer();
        onlinePlayers.remove(player);

    }

    @EventHandler
    public void onDimension(PlayerTeleportEvent e) {
        Player player = e.getPlayer();
        PlayerTeleportEvent.TeleportCause teleportCause = e.getCause();

        if (teleportCause == PlayerTeleportEvent.TeleportCause.END_PORTAL || teleportCause == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
            lastPortalLocation.put(player.getUniqueId(), e.getFrom());
        }

    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {

        if (!(e.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (e.getClickedInventory() == player.getInventory()) {
            return;
        }

        if (e.getInventory() == null) {
            return;
        }

        if ((e.getView().getTitle().equals(ChatColor.BLACK.toString() + ChatColor.BOLD + "Select Player to Track")) && !(e.getCurrentItem() == null)) {
            e.setCancelled(true);


            switch (e.getRawSlot()) {
                case 10, 11, 12, 13, 14, 15, 16:
                    if (e.getCurrentItem().getType().equals(Material.PLAYER_HEAD)) {
                        SkullMeta skullMeta = (SkullMeta) e.getCurrentItem().getItemMeta();
                        Player target = skullMeta.getOwningPlayer().getPlayer();
                        if (target == null) {
                            player.sendMessage(ChatColor.RED + "That player is not online");
                        }
                        playerTracking.put(player.getUniqueId(), target.getUniqueId());
                        player.sendMessage(ChatColor.WHITE.toString() + ChatColor.BOLD + "Now Tracking " + ChatColor.GREEN + target.getName());
                    }
                    break;
                case 19:
                    if (e.getCurrentItem().getType().equals(Material.ARROW)) {
                        guiPage.put(player.getUniqueId(), guiPage.get(player.getUniqueId()) - 1);
                        openPlayerSelect(player);
                        return;
                    }
                    break;
                case 25:
                    if (e.getCurrentItem().getType().equals(Material.ARROW)) {
                        guiPage.put(player.getUniqueId(), guiPage.get(player.getUniqueId()) + 1);
                        openPlayerSelect(player);
                        return;
                }
                    break;
                default:
                    return;
            }

            return;
        }

    }

    @EventHandler
    public void onClick(PlayerInteractEvent e) {
        Player player = e.getPlayer();

        if (e.getAction().equals(Action.LEFT_CLICK_AIR)) {
            if (e.getItem().getType().equals(Material.COMPASS)) {
                if (e.getItem().getItemMeta().getDisplayName().equals(ChatColor.GREEN.toString() + ChatColor.BOLD + "Player Tracker")) {
                    guiPage.putIfAbsent(player.getUniqueId(), 0);
                    openPlayerSelect(player);
                }

            }
        } else if (e.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
            if (e.getItem().getType().equals(Material.COMPASS)) {
                if (e.getItem().getItemMeta().getDisplayName().equals(ChatColor.GREEN.toString() + ChatColor.BOLD + "Player Tracker")) {
                    guiPage.putIfAbsent(player.getUniqueId(), 0);
                    openPlayerSelect(player);
                }

            }
        } else if (e.getAction().equals(Action.RIGHT_CLICK_AIR)) {
            if (e.getItem().getType().equals(Material.COMPASS)) {
                if (e.getItem().getItemMeta().getDisplayName().equals(ChatColor.GREEN.toString() + ChatColor.BOLD + "Player Tracker")) {
                    UUID targetId = playerTracking.get(player.getUniqueId());
                    if (targetId == null) {
                        player.sendMessage("The player doesn't exist");
                        return;
                    }
                    Player target = Bukkit.getPlayer(targetId);
                    if (target == null || !target.isOnline()) {
                        player.sendMessage(ChatColor.RED + "That player is not online!");
                        return;
                    }
                    if (target.getWorld().equals(player.getWorld())) {
                        player.setCompassTarget(target.getLocation());
                        player.sendMessage(ChatColor.WHITE + "Now tracking " + ChatColor.GREEN + target.getName());
                        return;
                    }

                    if ((lastPortalLocation.get(target.getUniqueId())) != null) {
                        player.setCompassTarget(lastPortalLocation.get(target.getUniqueId()));
                        player.sendMessage(ChatColor.GREEN + target.getName() + ChatColor.WHITE + " is in another dimension.");
                    } else {
                        player.sendMessage("Portal not found");
                    }

                }

            }
        } else if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            if (e.getItem().getType().equals(Material.COMPASS)) {
                if (e.getItem().getItemMeta().getDisplayName().equals(ChatColor.GREEN.toString() + ChatColor.BOLD + "Player Tracker")) {
                    UUID targetId = playerTracking.get(player.getUniqueId());
                    if (targetId == null) {
                        player.sendMessage("The player doesn't exist");
                        return;
                    }
                    Player target = Bukkit.getPlayer(targetId);
                    if (target == null || !target.isOnline()) {
                        player.sendMessage(ChatColor.RED + "That player is not online!");
                        return;
                    }
                    if (target.getWorld().equals(player.getWorld())) {
                        player.setCompassTarget(target.getLocation());
                        player.sendMessage(ChatColor.WHITE.toString() + ChatColor.BOLD + "Now tracking " + ChatColor.GREEN + target.getName());
                        return;
                    }

                    if ((lastPortalLocation.get(target.getUniqueId())) != null) {
                        player.setCompassTarget(lastPortalLocation.get(target.getUniqueId()));
                        player.sendMessage(ChatColor.GREEN + target.getName() + ChatColor.WHITE.toString() + ChatColor.BOLD + " is in another dimension.");
                    } else {
                        player.sendMessage("Portal not found");
                    }

                }

            }
        }


    }




}

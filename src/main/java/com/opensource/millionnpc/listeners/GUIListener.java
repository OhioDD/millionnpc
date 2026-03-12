package com.opensource.millionnpc.listeners;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.gui.*;
import com.opensource.millionnpc.managers.ChatInputManager;
import com.opensource.millionnpc.npc.NPC;
import com.opensource.millionnpc.npc.data.NPCInteraction;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class GUIListener implements Listener {
    
    private MillionNPC plugin;
    private Map<String, NPC> npcNameCache;
    
    public GUIListener(MillionNPC plugin) {
        this.plugin = plugin;
        this.npcNameCache = new HashMap<>();
    }
    
    private void rebuildNameCache() {
        npcNameCache.clear();
        for(NPC npc : plugin.getNPCManager().getAllNPCs()) {
            npcNameCache.put(npc.getName(), npc);
        }
    }
    
    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if(!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        
        String title = e.getView().getTitle();
        String stripped = ChatColor.stripColor(title);
        
        if(!stripped.contains("NPC") && !stripped.contains("Settings") && 
           !stripped.contains("Commands") && !stripped.contains("Customize") && 
           !stripped.contains("Equipment") && !stripped.contains("Hologram")) {
            return;
        }
        
        e.setCancelled(true);
        
        ItemStack item = e.getCurrentItem();
        if(item == null || item.getType() == Material.AIR || item.getType() == Material.GRAY_STAINED_GLASS_PANE) return;
        
        if(title.startsWith(ChatColor.DARK_GRAY + "NPC Manager")) {
            handleListGUI(p, e, item);
        } else if(title.startsWith(ChatColor.DARK_GRAY + "NPC: ")) {
            handleMainGUI(p, e, item, title);
        } else if(title.startsWith(ChatColor.DARK_GRAY + "Commands: ")) {
            handleCommandGUI(p, e, item, title);
        } else if(title.startsWith(ChatColor.DARK_GRAY + "Customize: ")) {
            handleCustomizeGUI(p, e, item, title);
        } else if(title.startsWith(ChatColor.DARK_GRAY + "Settings: ")) {
            handleSettingsGUI(p, e, item, title);
        } else if(title.startsWith(ChatColor.DARK_GRAY + "Equipment: ")) {
            handleEquipmentGUI(p, e, item, title);
        } else if(title.startsWith(ChatColor.DARK_GRAY + "Hologram: ")) {
            handleHologramGUI(p, e, item, title);
        }
    }
    
    private void handleListGUI(Player p, InventoryClickEvent e, ItemStack item) {
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        if(name.contains("Create New NPC")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.NPC_NAME, null, (player, input) -> {
                if(input == null || input.trim().isEmpty()) {
                    player.sendMessage(ChatColor.RED + "NPC name cannot be empty!");
                    return;
                }
                int id = plugin.getNPCManager().getNextId();
                NPC npc = plugin.getNPCManager().createNPC(String.valueOf(id), input.trim(), EntityType.VILLAGER, player.getLocation());
                if(npc != null) {
                    plugin.getNPCManager().saveNPCs();
                    player.sendMessage(ChatColor.GREEN + "Created NPC #" + id + ": " + input.trim());
                    new NPCMainGUI(plugin, npc, player).open();
                } else {
                    player.sendMessage(ChatColor.RED + "Failed to create NPC");
                }
            });
        } else {
            Collection<NPC> npcs = plugin.getNPCManager().getAllNPCs();
            int slot = e.getSlot();
            int index = 0;
            for(NPC npc : npcs) {
                if(index == slot) {
                    new NPCMainGUI(plugin, npc, p).open();
                    return;
                }
                index++;
            }
        }
    }
    
    private void handleMainGUI(Player p, InventoryClickEvent e, ItemStack item, String title) {
        String npcName = title.replace(ChatColor.DARK_GRAY + "NPC: " + ChatColor.YELLOW, "");
        NPC npc = findNPCByName(npcName);
        if(npc == null) {
            p.sendMessage(ChatColor.RED + "NPC not found");
            p.closeInventory();
            return;
        }
        
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        if(name.contains("Commands")) {
            new NPCCommandGUI(plugin, npc, p).open();
        } else if(name.contains("Customize")) {
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.contains("Settings")) {
            new NPCSettingsGUI(plugin, npc, p).open();
        } else if(name.contains("Hologram")) {
            new NPCHologramGUI(plugin, npc, p).open();
        } else if(name.contains("Teleport to NPC")) {
            p.closeInventory();
            p.teleport(npc.getLocation());
            p.sendMessage(ChatColor.GREEN + "Teleported!");
        } else if(name.contains("Move NPC Here")) {
            npc.setLocation(p.getLocation());
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "NPC moved to your location!");
            p.closeInventory();
        } else if(name.contains("Rename NPC")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.NPC_RENAME, npc, (player, input) -> {
                if(input == null || input.trim().isEmpty()) {
                    player.sendMessage(ChatColor.RED + "Name cannot be empty!");
                    new NPCMainGUI(plugin, npc, player).open();
                    return;
                }
                npc.setName(input.trim());
                plugin.getNPCManager().saveNPCs();
                plugin.getNPCManager().updateNPC(npc);
                player.sendMessage(ChatColor.GREEN + "Renamed to: " + input.trim());
                new NPCMainGUI(plugin, npc, player).open();
            });
        } else if(name.contains("Delete NPC")) {
            plugin.getNPCManager().removeNPC(npc.getId());
            plugin.getNPCManager().saveNPCs();
            p.sendMessage(ChatColor.GREEN + "NPC deleted");
            p.closeInventory();
        } else if(name.contains("Back")) {
            new NPCListGUI(plugin, p).open();
        }
    }

    
    private void handleCommandGUI(Player p, InventoryClickEvent e, ItemStack item, String title) {
        String npcName = title.replace(ChatColor.DARK_GRAY + "Commands: ", "");
        NPC npc = findNPCByName(npcName);
        if(npc == null) {
            p.sendMessage(ChatColor.RED + "NPC not found");
            p.closeInventory();
            return;
        }
        
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        if(name.contains("Add Console Command")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.CONSOLE_COMMAND, npc, (player, input) -> {
                if(input == null || input.trim().isEmpty()) {
                    player.sendMessage(ChatColor.RED + "Command cannot be empty!");
                    new NPCCommandGUI(plugin, npc, player).open();
                    return;
                }
                npc.addInteraction(new NPCInteraction(NPCInteraction.InteractionType.CONSOLE_COMMAND, input.trim()));
                plugin.getNPCManager().saveNPCs();
                player.sendMessage(ChatColor.GREEN + "Added console command!");
                new NPCCommandGUI(plugin, npc, player).open();
            });
        } else if(name.contains("Add Sound")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.SOUND_NAME, npc, (player, input) -> {
                try {
                    String soundName = input.trim().toUpperCase().replace(" ", "_");
                    Sound sound = Sound.valueOf(soundName);
                    npc.addInteraction(new NPCInteraction(NPCInteraction.InteractionType.SOUND, soundName));
                    plugin.getNPCManager().saveNPCs();
                    player.sendMessage(ChatColor.GREEN + "Added sound: " + soundName);
                    new NPCCommandGUI(plugin, npc, player).open();
                } catch(IllegalArgumentException ex) {
                    player.sendMessage(ChatColor.RED + "Invalid sound: " + input);
                    player.sendMessage(ChatColor.RED + "Example valid sounds: ENTITY_VILLAGER_YES, BLOCK_NOTE_BLOCK_PLING");
                    new NPCCommandGUI(plugin, npc, player).open();
                }
            });
        } else if(name.contains("Add Message")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.MESSAGE_TEXT, npc, (player, input) -> {
                if(input == null || input.trim().isEmpty()) {
                    player.sendMessage(ChatColor.RED + "Message cannot be empty!");
                    new NPCCommandGUI(plugin, npc, player).open();
                    return;
                }
                npc.addInteraction(new NPCInteraction(NPCInteraction.InteractionType.MESSAGE, input));
                plugin.getNPCManager().saveNPCs();
                player.sendMessage(ChatColor.GREEN + "Added message!");
                new NPCCommandGUI(plugin, npc, player).open();
            });
        } else if(name.contains("Clear All Commands")) {
            npc.getData().setInteractions(new ArrayList<>());
            plugin.getNPCManager().saveNPCs();
            p.sendMessage(ChatColor.GREEN + "Cleared all commands!");
            new NPCCommandGUI(plugin, npc, p).open();
        } else if(name.contains("Back")) {
            new NPCMainGUI(plugin, npc, p).open();
        } else if(e.getClick() == ClickType.RIGHT) {
            int slot = e.getSlot();
            if(slot < npc.getInteractions().size()) {
                npc.removeInteraction(slot);
                plugin.getNPCManager().saveNPCs();
                p.sendMessage(ChatColor.GREEN + "Removed command!");
                new NPCCommandGUI(plugin, npc, p).open();
            }
        }
    }
    
    private void handleCustomizeGUI(Player p, InventoryClickEvent e, ItemStack item, String title) {
        String npcName = title.replace(ChatColor.DARK_GRAY + "Customize: ", "");
        NPC npc = findNPCByName(npcName);
        if(npc == null) {
            p.sendMessage(ChatColor.RED + "NPC not found");
            p.closeInventory();
            return;
        }
        
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        if(name.contains("Change Skin")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.SKIN_USERNAME, npc, (player, input) -> {
                player.sendMessage(ChatColor.YELLOW + "Fetching skin for: " + input);
                plugin.getSkinManager().getSkin(input).thenAccept(skinData -> {
                    org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                        if(skinData == null) {
                            player.sendMessage(ChatColor.RED + "Failed to fetch skin for: " + input);
                            player.sendMessage(ChatColor.RED + "Make sure the username is correct and the player exists!");
                            new NPCCustomizeGUI(plugin, npc, player).open();
                            return;
                        }
                        npc.getData().setSkinTexture(skinData.getValue());
                        npc.getData().setSkinSignature(skinData.getSignature());
                        npc.setSkin(input);
                        plugin.getNPCManager().saveNPCs();
                        plugin.getNPCManager().updateNPC(npc);
                        player.sendMessage(ChatColor.GREEN + "Skin updated to: " + input);
                        new NPCCustomizeGUI(plugin, npc, player).open();
                    });
                }).exceptionally(ex -> {
                    org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                        player.sendMessage(ChatColor.RED + "Error fetching skin: " + ex.getMessage());
                        new NPCCustomizeGUI(plugin, npc, player).open();
                    });
                    return null;
                });
            });
        } else if(name.equals("Villager")) {
            npc.setType(EntityType.VILLAGER);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Villager!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Armor Stand")) {
            npc.setType(EntityType.ARMOR_STAND);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Armor Stand!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Zombie")) {
            npc.setType(EntityType.ZOMBIE);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Zombie!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Skeleton")) {
            npc.setType(EntityType.SKELETON);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Skeleton!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Piglin")) {
            npc.setType(EntityType.PIGLIN);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Piglin!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Pillager")) {
            npc.setType(EntityType.PILLAGER);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Pillager!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Witch")) {
            npc.setType(EntityType.WITCH);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Witch!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Enderman")) {
            npc.setType(EntityType.ENDERMAN);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Enderman!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Creeper")) {
            npc.setType(EntityType.CREEPER);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Creeper!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.equals("Iron Golem")) {
            npc.setType(EntityType.IRON_GOLEM);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Changed to Iron Golem!");
            new NPCCustomizeGUI(plugin, npc, p).open();
        } else if(name.contains("Equipment")) {
            new NPCEquipmentGUI(plugin, npc, p).open();
        } else if(name.contains("Back")) {
            new NPCMainGUI(plugin, npc, p).open();
        }
    }
    
    private void handleSettingsGUI(Player p, InventoryClickEvent e, ItemStack item, String title) {
        String npcName = title.replace(ChatColor.DARK_GRAY + "Settings: ", "");
        NPC npc = findNPCByName(npcName);
        if(npc == null) {
            p.sendMessage(ChatColor.RED + "NPC not found");
            p.closeInventory();
            return;
        }
        
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        if(name.contains("Glowing Effect")) {
            boolean newValue = !npc.isGlowing();
            npc.setGlowing(newValue);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Glow: " + (newValue ? "ON" : "OFF"));
            new NPCSettingsGUI(plugin, npc, p).open();
        } else if(name.contains("Show Name")) {
            boolean newValue = !npc.getData().isShowName();
            npc.getData().setShowName(newValue);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Show name: " + (newValue ? "ON" : "OFF"));
            new NPCSettingsGUI(plugin, npc, p).open();
        } else if(name.contains("Immortal")) {
            boolean newValue = !npc.getData().isInvulnerable();
            npc.getData().setInvulnerable(newValue);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Immortal: " + (newValue ? "ON" : "OFF"));
            new NPCSettingsGUI(plugin, npc, p).open();
        } else if(name.contains("Click Cooldown")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.COOLDOWN_SECONDS, npc, (player, input) -> {
                try {
                    int seconds = Integer.parseInt(input.trim());
                    if(seconds < 0) {
                        player.sendMessage(ChatColor.RED + "Cooldown must be 0 or greater!");
                        new NPCSettingsGUI(plugin, npc, player).open();
                        return;
                    }
                    npc.setCooldown(seconds);
                    plugin.getNPCManager().saveNPCs();
                    player.sendMessage(ChatColor.GREEN + "Cooldown set to " + seconds + " seconds");
                    new NPCSettingsGUI(plugin, npc, player).open();
                } catch(NumberFormatException ex) {
                    player.sendMessage(ChatColor.RED + "Invalid number: " + input);
                    player.sendMessage(ChatColor.RED + "Please enter a whole number (e.g., 5)");
                    new NPCSettingsGUI(plugin, npc, player).open();
                }
            });
        } else if(name.contains("Gravity")) {
            boolean newValue = !npc.getData().hasGravity();
            npc.getData().setHasGravity(newValue);
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Gravity: " + (newValue ? "ON" : "OFF"));
            new NPCSettingsGUI(plugin, npc, p).open();
        } else if(name.contains("Back")) {
            new NPCMainGUI(plugin, npc, p).open();
        }
    }
    
    private void handleEquipmentGUI(Player p, InventoryClickEvent e, ItemStack item, String title) {
        String npcName = title.replace(ChatColor.DARK_GRAY + "Equipment: ", "");
        NPC npc = findNPCByName(npcName);
        if(npc == null) {
            p.sendMessage(ChatColor.RED + "NPC not found");
            p.closeInventory();
            return;
        }
        
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        ItemStack held = p.getInventory().getItemInMainHand();
        
        if(name.contains("Back")) {
            new NPCCustomizeGUI(plugin, npc, p).open();
            return;
        }
        
        if(e.getClick() == ClickType.RIGHT) {
            if(name.contains("Helmet")) npc.setHelmet(null);
            else if(name.contains("Chestplate")) npc.setChestplate(null);
            else if(name.contains("Leggings")) npc.setLeggings(null);
            else if(name.contains("Boots")) npc.setBoots(null);
            else if(name.contains("Main Hand")) npc.setMainHand(null);
            else if(name.contains("Off Hand")) npc.setOffHand(null);
            
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Removed!");
            new NPCEquipmentGUI(plugin, npc, p).open();
            return;
        }
        
        if(held == null || held.getType() == Material.AIR) {
            p.sendMessage(ChatColor.RED + "Hold an item in your hand!");
            return;
        }
        
        if(name.contains("Helmet")) {
            npc.setHelmet(held.clone());
        } else if(name.contains("Chestplate")) {
            npc.setChestplate(held.clone());
        } else if(name.contains("Leggings")) {
            npc.setLeggings(held.clone());
        } else if(name.contains("Boots")) {
            npc.setBoots(held.clone());
        } else if(name.contains("Main Hand")) {
            npc.setMainHand(held.clone());
        } else if(name.contains("Off Hand")) {
            npc.setOffHand(held.clone());
        }
        
        plugin.getNPCManager().saveNPCs();
        plugin.getNPCManager().updateNPC(npc);
        p.sendMessage(ChatColor.GREEN + "Equipped!");
        new NPCEquipmentGUI(plugin, npc, p).open();
    }
    
    private void handleHologramGUI(Player p, InventoryClickEvent e, ItemStack item, String title) {
        String npcName = title.replace(ChatColor.DARK_GRAY + "Hologram: ", "");
        NPC npc = findNPCByName(npcName);
        if(npc == null) {
            p.sendMessage(ChatColor.RED + "NPC not found");
            p.closeInventory();
            return;
        }
        
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        if(name.contains("Add Line")) {
            p.closeInventory();
            plugin.getChatInputManager().requestInput(p, ChatInputManager.InputType.HOLOGRAM_LINE, npc, (player, input) -> {
                if(input == null || input.trim().isEmpty()) {
                    player.sendMessage(ChatColor.RED + "Hologram line cannot be empty!");
                    new NPCHologramGUI(plugin, npc, player).open();
                    return;
                }
                npc.getHologramLines().add(input);
                plugin.getNPCManager().saveNPCs();
                plugin.getNPCManager().updateNPC(npc);
                player.sendMessage(ChatColor.GREEN + "Added hologram line!");
                new NPCHologramGUI(plugin, npc, player).open();
            });
        } else if(name.contains("Clear All Lines")) {
            npc.setHologramLines(new ArrayList<>());
            plugin.getNPCManager().saveNPCs();
            plugin.getNPCManager().updateNPC(npc);
            p.sendMessage(ChatColor.GREEN + "Cleared hologram!");
            new NPCHologramGUI(plugin, npc, p).open();
        } else if(name.contains("Back")) {
            new NPCMainGUI(plugin, npc, p).open();
        } else if(name.contains("Line") && e.getClick() == ClickType.RIGHT) {
            int lineNum = Integer.parseInt(name.replace("Line ", "")) - 1;
            if(lineNum >= 0 && lineNum < npc.getHologramLines().size()) {
                npc.getHologramLines().remove(lineNum);
                plugin.getNPCManager().saveNPCs();
                plugin.getNPCManager().updateNPC(npc);
                p.sendMessage(ChatColor.GREEN + "Removed line!");
                new NPCHologramGUI(plugin, npc, p).open();
            }
        }
    }
    
    private NPC findNPCByName(String name) {
        if(npcNameCache.isEmpty()) {
            rebuildNameCache();
        }
        
        NPC npc = npcNameCache.get(name);
        if(npc == null) {
            rebuildNameCache();
            npc = npcNameCache.get(name);
        }
        
        return npc;
    }
}

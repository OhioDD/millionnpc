package com.opensource.millionnpc.gui;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class NPCEditorGUI {
    
    private final MillionNPC plugin;
    private final NPC npc;
    private final Player player;
    
    public NPCEditorGUI(MillionNPC plugin, NPC npc, Player player) {
        this.plugin = plugin;
        this.npc = npc;
        this.player = player;
    }
    
    public void open() {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_PURPLE + "NPC: " + npc.getName());
        
        inv.setItem(10, createItem(Material.NAME_TAG, ChatColor.GOLD + "Name",
            ChatColor.WHITE + npc.getName(),
            ChatColor.GRAY + "ID: " + ChatColor.YELLOW + "#" + npc.getId()));
        
        inv.setItem(11, createItem(Material.PLAYER_HEAD, ChatColor.GOLD + "Skin",
            ChatColor.WHITE + (npc.getSkin() != null ? npc.getSkin() : "Default"),
            ChatColor.GRAY + "Change: " + ChatColor.YELLOW + "/npc skin " + npc.getId() + " <username>"));
        
        inv.setItem(12, createItem(Material.GLOWSTONE_DUST, ChatColor.GOLD + "Glow: " + (npc.isGlowing() ? ChatColor.GREEN + "ON" : ChatColor.RED + "OFF"),
            ChatColor.YELLOW + "Click to toggle"));
        
        inv.setItem(13, createItem(Material.ENDER_PEARL, ChatColor.GOLD + "Teleport NPC Here",
            ChatColor.YELLOW + "Click to move NPC to you"));
        
        inv.setItem(14, createItem(Material.DIAMOND_HELMET, ChatColor.GOLD + "Equipment",
            ChatColor.GRAY + "Hold item and click slot below",
            ChatColor.YELLOW + "Helmet | Chest | Legs | Boots | Hand | Off"));
        
        String cooldownText = npc.getCooldown() > 0 ? 
            ChatColor.GREEN + String.valueOf(npc.getCooldown()) + "s" : 
            ChatColor.GRAY + "None";
        inv.setItem(15, createItem(Material.CLOCK, ChatColor.GOLD + "Cooldown",
            ChatColor.GRAY + "Current: " + cooldownText,
            ChatColor.YELLOW + "/cooldown " + npc.getId() + " <seconds>"));
        
        String hologramText = !npc.getHologramLines().isEmpty() ? 
            ChatColor.GREEN + String.valueOf(npc.getHologramLines().size()) + " lines" : 
            ChatColor.GRAY + "None";
        inv.setItem(16, createItem(Material.NAME_TAG, ChatColor.GOLD + "Hologram",
            ChatColor.GRAY + "Lines: " + hologramText,
            ChatColor.YELLOW + "/hologram " + npc.getId() + " <text>"));
        
        inv.setItem(25, createItem(Material.COMMAND_BLOCK, ChatColor.GOLD + "Commands",
            ChatColor.GRAY + "Total: " + ChatColor.WHITE + npc.getInteractions().size(),
            ChatColor.YELLOW + "/cmd " + npc.getId() + " <type> <value>",
            ChatColor.GRAY + "Types: command, console, message,",
            ChatColor.GRAY + "sound, title, actionbar",
            ChatColor.YELLOW + "/listcmd " + npc.getId(),
            ChatColor.YELLOW + "/clearcmd " + npc.getId()));
        
        inv.setItem(26, createItem(Material.BARRIER, ChatColor.RED + "Delete NPC",
            ChatColor.GRAY + "Remove: " + ChatColor.YELLOW + "/npc remove " + npc.getId()));
        
        inv.setItem(19, npc.getHelmet() != null ? npc.getHelmet().clone() : new ItemStack(Material.AIR));
        inv.setItem(20, npc.getChestplate() != null ? npc.getChestplate().clone() : new ItemStack(Material.AIR));
        inv.setItem(21, npc.getLeggings() != null ? npc.getLeggings().clone() : new ItemStack(Material.AIR));
        inv.setItem(22, npc.getBoots() != null ? npc.getBoots().clone() : new ItemStack(Material.AIR));
        inv.setItem(23, npc.getMainHand() != null ? npc.getMainHand().clone() : new ItemStack(Material.AIR));
        inv.setItem(24, npc.getOffHand() != null ? npc.getOffHand().clone() : new ItemStack(Material.AIR));
        
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        
        for (int i : new int[]{0,1,2,3,4,5,6,7,8,9,17,18}) {
            inv.setItem(i, glass);
        }
        
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            player.openInventory(inv);
        });
    }
    
    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        List<String> loreList = new ArrayList<>();
        for (String line : lore) {
            loreList.add(line);
        }
        meta.setLore(loreList);
        item.setItemMeta(meta);
        return item;
    }
}

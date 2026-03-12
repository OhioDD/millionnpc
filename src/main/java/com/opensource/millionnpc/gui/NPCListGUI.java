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
import java.util.Collection;
import java.util.List;

public class NPCListGUI {
    
    private MillionNPC plugin;
    private Player player;
    
    public NPCListGUI(MillionNPC plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }
    
    public void open() {
        Collection<NPC> npcs = plugin.getNPCManager().getAllNPCs();
        
        if(npcs.isEmpty()) {
            Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "NPC Manager");
            
            ItemStack create = new ItemStack(Material.EMERALD);
            ItemMeta createMeta = create.getItemMeta();
            createMeta.setDisplayName(ChatColor.GREEN + "Create New NPC");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Click to create your first NPC");
            createMeta.setLore(lore);
            create.setItemMeta(createMeta);
            
            inv.setItem(13, create);
            player.openInventory(inv);
            return;
        }
        
        int size = Math.min(54, ((npcs.size() + 8) / 9) * 9);
        if(size < 27) size = 27;
        
        Inventory inv = Bukkit.createInventory(null, size, ChatColor.DARK_GRAY + "NPC Manager");
        
        int slot = 0;
        for(NPC npc : npcs) {
            if(slot >= size - 9) break;
            
            ItemStack item = new ItemStack(Material.PLAYER_HEAD);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.YELLOW + npc.getName());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "ID: " + ChatColor.WHITE + npc.getId());
            lore.add(ChatColor.GRAY + "Type: " + ChatColor.WHITE + npc.getType().name());
            lore.add(ChatColor.GRAY + "Actions: " + ChatColor.WHITE + npc.getInteractions().size());
            lore.add("");
            lore.add(ChatColor.GREEN + "Click to manage");
            meta.setLore(lore);
            item.setItemMeta(meta);
            
            inv.setItem(slot++, item);
        }
        
        ItemStack create = new ItemStack(Material.EMERALD);
        ItemMeta createMeta = create.getItemMeta();
        createMeta.setDisplayName(ChatColor.GREEN + "Create New NPC");
        create.setItemMeta(createMeta);
        inv.setItem(size - 5, create);
        
        player.openInventory(inv);
    }
}

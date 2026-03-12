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

public class NPCHologramGUI {
    
    private MillionNPC plugin;
    private NPC npc;
    private Player player;
    
    public NPCHologramGUI(MillionNPC plugin, NPC npc, Player player) {
        this.plugin = plugin;
        this.npc = npc;
        this.player = player;
    }
    
    public void open() {
        Inventory inv = Bukkit.createInventory(null, 45, ChatColor.DARK_GRAY + "Hologram: " + npc.getName());
        
        List<String> lines = npc.getHologramLines();
        int slot = 10;
        for(int i = 0; i < lines.size() && slot < 35; i++) {
            ItemStack line = new ItemStack(Material.PAPER);
            ItemMeta lineMeta = line.getItemMeta();
            lineMeta.setDisplayName(ChatColor.YELLOW + "Line " + (i + 1));
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + lines.get(i));
            lore.add("");
            lore.add(ChatColor.RED + "Right-click to remove");
            lineMeta.setLore(lore);
            line.setItemMeta(lineMeta);
            inv.setItem(slot++, line);
        }
        
        ItemStack add = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta addMeta = add.getItemMeta();
        addMeta.setDisplayName(ChatColor.GREEN + "Add Line");
        List<String> addLore = new ArrayList<>();
        addLore.add(ChatColor.GRAY + "Add new hologram line");
        addLore.add(ChatColor.GRAY + "Use & for colors");
        addLore.add("");
        addLore.add(ChatColor.GREEN + "Click to add");
        addMeta.setLore(addLore);
        add.setItemMeta(addMeta);
        
        ItemStack clear = new ItemStack(Material.LAVA_BUCKET);
        ItemMeta clearMeta = clear.getItemMeta();
        clearMeta.setDisplayName(ChatColor.RED + "Clear All Lines");
        clear.setItemMeta(clearMeta);
        
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(ChatColor.GRAY + "Back");
        back.setItemMeta(backMeta);
        
        inv.setItem(38, add);
        inv.setItem(42, clear);
        inv.setItem(40, back);
        
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        
        for(int i = 0; i < 45; i++) {
            if(inv.getItem(i) == null) {
                inv.setItem(i, glass);
            }
        }
        
        player.openInventory(inv);
    }
}

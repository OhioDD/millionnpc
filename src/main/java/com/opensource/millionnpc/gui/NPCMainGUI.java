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

public class NPCMainGUI {
    
    private MillionNPC plugin;
    private NPC npc;
    private Player player;
    
    public NPCMainGUI(MillionNPC plugin, NPC npc, Player player) {
        this.plugin = plugin;
        this.npc = npc;
        this.player = player;
    }
    
    public void open() {
        Inventory inv = Bukkit.createInventory(null, 45, ChatColor.DARK_GRAY + "NPC: " + ChatColor.YELLOW + npc.getName());
        
        ItemStack commands = new ItemStack(Material.COMMAND_BLOCK);
        ItemMeta cmdMeta = commands.getItemMeta();
        cmdMeta.setDisplayName(ChatColor.GOLD + "Commands");
        List<String> cmdLore = new ArrayList<>();
        cmdLore.add(ChatColor.GRAY + "Manage NPC click actions");
        cmdLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getInteractions().size());
        cmdLore.add("");
        cmdLore.add(ChatColor.GREEN + "Click to manage");
        cmdMeta.setLore(cmdLore);
        commands.setItemMeta(cmdMeta);
        
        ItemStack customize = new ItemStack(Material.ARMOR_STAND);
        ItemMeta custMeta = customize.getItemMeta();
        custMeta.setDisplayName(ChatColor.AQUA + "Customize");
        List<String> custLore = new ArrayList<>();
        custLore.add(ChatColor.GRAY + "Change entity type & skin");
        custLore.add(ChatColor.GRAY + "Type: " + ChatColor.WHITE + npc.getType().name());
        custLore.add("");
        custLore.add(ChatColor.GREEN + "Click to customize");
        custMeta.setLore(custLore);
        customize.setItemMeta(custMeta);
        
        ItemStack settings = new ItemStack(Material.REDSTONE);
        ItemMeta setMeta = settings.getItemMeta();
        setMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "Settings");
        List<String> setLore = new ArrayList<>();
        setLore.add(ChatColor.GRAY + "Glow, name, immortal, etc");
        setLore.add("");
        setLore.add(ChatColor.GREEN + "Click to configure");
        setMeta.setLore(setLore);
        settings.setItemMeta(setMeta);
        
        ItemStack hologram = new ItemStack(Material.NAME_TAG);
        ItemMeta holoMeta = hologram.getItemMeta();
        holoMeta.setDisplayName(ChatColor.YELLOW + "Hologram");
        List<String> holoLore = new ArrayList<>();
        holoLore.add(ChatColor.GRAY + "Text above NPC");
        holoLore.add(ChatColor.GRAY + "Lines: " + ChatColor.WHITE + npc.getHologramLines().size());
        holoLore.add("");
        holoLore.add(ChatColor.GREEN + "Click to edit");
        holoMeta.setLore(holoLore);
        hologram.setItemMeta(holoMeta);
        
        ItemStack tp = new ItemStack(Material.ENDER_PEARL);
        ItemMeta tpMeta = tp.getItemMeta();
        tpMeta.setDisplayName(ChatColor.GREEN + "Teleport to NPC");
        tp.setItemMeta(tpMeta);
        
        ItemStack move = new ItemStack(Material.COMPASS);
        ItemMeta moveMeta = move.getItemMeta();
        moveMeta.setDisplayName(ChatColor.BLUE + "Move NPC Here");
        List<String> moveLore = new ArrayList<>();
        moveLore.add(ChatColor.GRAY + "Moves NPC to your location");
        moveMeta.setLore(moveLore);
        move.setItemMeta(moveMeta);
        
        ItemStack rename = new ItemStack(Material.PAPER);
        ItemMeta renameMeta = rename.getItemMeta();
        renameMeta.setDisplayName(ChatColor.WHITE + "Rename NPC");
        List<String> renameLore = new ArrayList<>();
        renameLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getName());
        renameMeta.setLore(renameLore);
        rename.setItemMeta(renameMeta);
        
        ItemStack delete = new ItemStack(Material.BARRIER);
        ItemMeta delMeta = delete.getItemMeta();
        delMeta.setDisplayName(ChatColor.RED + "Delete NPC");
        List<String> delLore = new ArrayList<>();
        delLore.add(ChatColor.DARK_RED + "This cannot be undone!");
        delMeta.setLore(delLore);
        delete.setItemMeta(delMeta);
        
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(ChatColor.GRAY + "Back to List");
        back.setItemMeta(backMeta);
        
        inv.setItem(11, commands);
        inv.setItem(13, customize);
        inv.setItem(15, settings);
        inv.setItem(20, hologram);
        inv.setItem(22, tp);
        inv.setItem(24, move);
        inv.setItem(29, rename);
        inv.setItem(33, delete);
        inv.setItem(40, back);
        
        for(int i = 0; i < 45; i++) {
            if(inv.getItem(i) == null) {
                inv.setItem(i, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
            }
        }
        
        player.openInventory(inv);
    }
}

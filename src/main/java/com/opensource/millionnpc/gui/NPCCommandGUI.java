package com.opensource.millionnpc.gui;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.npc.NPC;
import com.opensource.millionnpc.npc.data.NPCInteraction;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class NPCCommandGUI {
    
    private MillionNPC plugin;
    private NPC npc;
    private Player player;
    
    public NPCCommandGUI(MillionNPC plugin, NPC npc, Player player) {
        this.plugin = plugin;
        this.npc = npc;
        this.player = player;
    }
    
    public void open() {
        Inventory inv = Bukkit.createInventory(null, 54, ChatColor.DARK_GRAY + "Commands: " + npc.getName());
        
        List<NPCInteraction> interactions = npc.getInteractions();
        int slot = 0;
        for(int i = 0; i < interactions.size() && slot < 45; i++) {
            NPCInteraction interaction = interactions.get(i);
            
            Material mat = Material.COMMAND_BLOCK;
            if(interaction.getType() == NPCInteraction.InteractionType.SOUND) {
                mat = Material.NOTE_BLOCK;
            } else if(interaction.getType() == NPCInteraction.InteractionType.MESSAGE) {
                mat = Material.WRITABLE_BOOK;
            }
            
            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.YELLOW + interaction.getType().name());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + interaction.getValue());
            lore.add("");
            lore.add(ChatColor.RED + "Right-click to remove");
            meta.setLore(lore);
            item.setItemMeta(meta);
            
            inv.setItem(slot++, item);
        }
        
        ItemStack addConsole = new ItemStack(Material.COMMAND_BLOCK);
        ItemMeta consoleMeta = addConsole.getItemMeta();
        consoleMeta.setDisplayName(ChatColor.GREEN + "Add Console Command");
        List<String> consoleLore = new ArrayList<>();
        consoleLore.add(ChatColor.GRAY + "Runs command as console");
        consoleLore.add(ChatColor.GRAY + "Use %player% for player name");
        consoleLore.add("");
        consoleLore.add(ChatColor.GREEN + "Click to add");
        consoleMeta.setLore(consoleLore);
        addConsole.setItemMeta(consoleMeta);
        
        ItemStack addSound = new ItemStack(Material.NOTE_BLOCK);
        ItemMeta soundMeta = addSound.getItemMeta();
        soundMeta.setDisplayName(ChatColor.GREEN + "Add Sound");
        List<String> soundLore = new ArrayList<>();
        soundLore.add(ChatColor.GRAY + "Plays a sound to player");
        soundLore.add(ChatColor.GRAY + "Example: ENTITY_VILLAGER_YES");
        soundLore.add("");
        soundLore.add(ChatColor.GREEN + "Click to add");
        soundMeta.setLore(soundLore);
        addSound.setItemMeta(soundMeta);
        
        ItemStack addMessage = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta msgMeta = addMessage.getItemMeta();
        msgMeta.setDisplayName(ChatColor.GREEN + "Add Message");
        List<String> msgLore = new ArrayList<>();
        msgLore.add(ChatColor.GRAY + "Sends chat message to player");
        msgLore.add(ChatColor.GRAY + "Use & for color codes");
        msgLore.add("");
        msgLore.add(ChatColor.GREEN + "Click to add");
        msgMeta.setLore(msgLore);
        addMessage.setItemMeta(msgMeta);
        
        ItemStack clear = new ItemStack(Material.LAVA_BUCKET);
        ItemMeta clearMeta = clear.getItemMeta();
        clearMeta.setDisplayName(ChatColor.RED + "Clear All Commands");
        clear.setItemMeta(clearMeta);
        
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(ChatColor.GRAY + "Back");
        back.setItemMeta(backMeta);
        
        inv.setItem(47, addConsole);
        inv.setItem(49, addSound);
        inv.setItem(51, addMessage);
        inv.setItem(45, clear);
        inv.setItem(53, back);
        
        player.openInventory(inv);
    }
}

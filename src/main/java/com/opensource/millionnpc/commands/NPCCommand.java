package com.opensource.millionnpc.commands;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.gui.NPCListGUI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import java.util.*;

public class NPCCommand implements CommandExecutor, TabCompleter {
    
    private MillionNPC plugin;
    
    public NPCCommand(MillionNPC plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Players only");
            return true;
        }
        
        Player p = (Player) sender;
        
        if(args.length > 0 && args[0].equalsIgnoreCase("help")) {
            showHelp(p);
            return true;
        }
        
        new NPCListGUI(plugin, p).open();
        return true;
    }
    
    private void showHelp(Player p) {
        p.sendMessage("");
        p.sendMessage(ChatColor.GOLD + "═══════════════════════════════");
        p.sendMessage(ChatColor.YELLOW + "       MillionNPC Help");
        p.sendMessage(ChatColor.GOLD + "═══════════════════════════════");
        p.sendMessage("");
        p.sendMessage(ChatColor.GREEN + "/npc" + ChatColor.GRAY + " - Opens the NPC manager GUI");
        p.sendMessage(ChatColor.GREEN + "/npc help" + ChatColor.GRAY + " - Shows this help menu");
        p.sendMessage("");
        p.sendMessage(ChatColor.YELLOW + "Features:");
        p.sendMessage(ChatColor.GRAY + "• Create & manage NPCs");
        p.sendMessage(ChatColor.GRAY + "• Add commands (console/sound/message)");
        p.sendMessage(ChatColor.GRAY + "• Customize entity type & skin");
        p.sendMessage(ChatColor.GRAY + "• Equipment management");
        p.sendMessage(ChatColor.GRAY + "• Hologram text above NPCs");
        p.sendMessage(ChatColor.GRAY + "• Settings (glow, immortal, cooldown)");
        p.sendMessage("");
        p.sendMessage(ChatColor.GOLD + "═══════════════════════════════");
        p.sendMessage("");
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> list = new ArrayList<>();
        if(args.length == 1) {
            list.add("help");
        }
        return list;
    }
}

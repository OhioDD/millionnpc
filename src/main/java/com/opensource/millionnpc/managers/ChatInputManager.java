package com.opensource.millionnpc.managers;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.npc.NPC;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

public class ChatInputManager implements Listener {
    
    private MillionNPC plugin;
    private Map<UUID, ChatInput> waitingForInput;
    private Map<UUID, Long> inputTimeouts;
    private static final long INPUT_TIMEOUT_MS = 60000;
    
    public ChatInputManager(MillionNPC plugin) {
        this.plugin = plugin;
        this.waitingForInput = new HashMap<>();
        this.inputTimeouts = new HashMap<>();
    }
    
    public void requestInput(Player player, InputType type, NPC npc, BiConsumer<Player, String> callback) {
        waitingForInput.put(player.getUniqueId(), new ChatInput(type, npc, callback));
        inputTimeouts.put(player.getUniqueId(), System.currentTimeMillis());
        player.closeInventory();
        
        switch(type) {
            case NPC_NAME:
                player.sendMessage("§e§l» §7Type the NPC name in chat (or 'cancel' to abort)");
                break;
            case NPC_RENAME:
                player.sendMessage("§e§l» §7Type the new name in chat (or 'cancel' to abort)");
                break;
            case CONSOLE_COMMAND:
                player.sendMessage("§e§l» §7Type the console command (use %player% for player name)");
                player.sendMessage("§7Example: give %player% diamond 1");
                player.sendMessage("§7Type 'cancel' to abort");
                break;
            case SOUND_NAME:
                player.sendMessage("§e§l» §7Type the sound name");
                player.sendMessage("§7Example: ENTITY_VILLAGER_YES");
                player.sendMessage("§7Type 'cancel' to abort");
                break;
            case MESSAGE_TEXT:
                player.sendMessage("§e§l» §7Type the message (use & for colors)");
                player.sendMessage("§7Example: &aWelcome to the server!");
                player.sendMessage("§7Type 'cancel' to abort");
                break;
            case SKIN_USERNAME:
                player.sendMessage("§e§l» §7Type the Minecraft username for skin");
                player.sendMessage("§7Example: Notch");
                player.sendMessage("§7Type 'cancel' to abort");
                break;
            case COOLDOWN_SECONDS:
                player.sendMessage("§e§l» §7Type cooldown in seconds (number only)");
                player.sendMessage("§7Example: 5");
                player.sendMessage("§7Type 'cancel' to abort");
                break;
            case HOLOGRAM_LINE:
                player.sendMessage("§e§l» §7Type the hologram line (use & for colors)");
                player.sendMessage("§7Example: &6&lCLICK ME");
                player.sendMessage("§7Type 'cancel' to abort");
                break;
        }
    }
    
    public boolean handleInput(Player player, String message) {
        UUID uuid = player.getUniqueId();
        if(!waitingForInput.containsKey(uuid)) {
            return false;
        }
        
        long timeout = inputTimeouts.getOrDefault(uuid, 0L);
        if(System.currentTimeMillis() - timeout > INPUT_TIMEOUT_MS) {
            waitingForInput.remove(uuid);
            inputTimeouts.remove(uuid);
            player.sendMessage("§c§l» §7Input timed out");
            return true;
        }
        
        ChatInput input = waitingForInput.remove(uuid);
        inputTimeouts.remove(uuid);
        
        if(message.equalsIgnoreCase("cancel")) {
            player.sendMessage("§c§l» §7Cancelled");
            return true;
        }
        
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
            input.callback.accept(player, message);
        });
        return true;
    }
    
    public boolean isWaitingForInput(Player player) {
        return waitingForInput.containsKey(player.getUniqueId());
    }
    
    public void cancelInput(Player player) {
        waitingForInput.remove(player.getUniqueId());
        inputTimeouts.remove(player.getUniqueId());
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        cancelInput(event.getPlayer());
    }
    
    public enum InputType {
        NPC_NAME,
        NPC_RENAME,
        CONSOLE_COMMAND,
        SOUND_NAME,
        MESSAGE_TEXT,
        SKIN_USERNAME,
        COOLDOWN_SECONDS,
        HOLOGRAM_LINE
    }
    
    private static class ChatInput {
        InputType type;
        NPC npc;
        BiConsumer<Player, String> callback;
        
        ChatInput(InputType type, NPC npc, BiConsumer<Player, String> callback) {
            this.type = type;
            this.npc = npc;
            this.callback = callback;
        }
    }
}

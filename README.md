# MillionNPC

Premium open-source NPC plugin for Minecraft Paper/Spigot servers.

## Features

- Multiple entity types (Player, Zombie, Villager, etc.)
- Custom skins (username, UUID, texture URL)
- Full equipment system
- Glowing effects
- Click interactions (commands, messages, console commands)
- Packet-based rendering
- Auto-save with YAML storage
- View distance optimization
- Click cooldown system
- No dependencies except Paper

## Commands

```
/npc create <id> <name> [type]
/npc remove <id>
/npc list
/npc edit <id> <property> <value>
/npc skin <id> <username|url>
/npc equip <id> <slot>
/npc interact <id> <add|remove|list>
/npc tp <id>
```

## Build

```bash
gradlew.bat build
```

## Requirements

- Java 17+
- Paper 1.20+ or Spigot 1.20+
- Minecraft 1.20 - 1.21.4+

## License

MIT License

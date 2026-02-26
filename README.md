# AParkour

Parkour plugin for **Minecraft 1.21** (Paper). Original plugin by DavidML16; patched and updated for modern versions with FancyHolograms support.

## Features

- Parkour courses with start/end plates and checkpoints
- Leaderboards and top-times holograms (FancyHolograms)
- Stats and plate holograms that face the player
- Configurable sounds, items, command blocker, rewards, and more

## Requirements

- **Paper** 1.21 (or compatible server)
- **FancyHolograms** (optional, for holograms)
- PlaceholderAPI, Vault, Multiverse-Core (optional soft dependencies)

## Installation

1. Install [FancyHolograms](https://modrinth.com/plugin/fancyholograms) if you want holograms.
2. Put the AParkour jar in your server `plugins` folder.
3. Restart the server and edit `plugins/AParkour/config.yml` as needed.
4. Create parkour courses via the in-game setup.

## Configuration

After the first run, `config.yml` is created and updated automatically with new options while keeping your values.

### Holograms

- **Hologram.Enabled** – Enable/disable all holograms (requires FancyHolograms).
- **Hologram.ReloadInterval** – Reload interval in seconds for top-times hologram and GUI.
- **Hologram.TopTimesFacePlayer** – Top-times hologram rotates to face the player (like start/end plates).
- **Hologram.TopTimesEntries** – Number of leaderboard entries shown (1–10).

### Other options

- Language, database (MySQL), parkour gamemode, join by GUI, command blocker, sounds, parkour items, action bar timer, return on fly/fall, kick on fail, firework on end, etc. See `config.yml` comments.

## Commands & permissions

- `/aparkour`, `/apk`, `/pk` – Main command (see in-game for subcommands).

## Credits

- **Author:** DavidML16  
- **Patched/updated for 1.21 & FancyHolograms:** nayskutzu

## License

See [LICENSE](LICENSE) file.

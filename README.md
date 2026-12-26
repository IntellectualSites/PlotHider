# PlotHider
[![Join us on Discord](https://img.shields.io/discord/268444645527126017.svg?label=&logo=discord&logoColor=ffffff&color=7389D8&labelColor=6A7EC2)](https://discord.gg/intellectualsites)
[![bStats Servers](https://img.shields.io/bstats/servers/6412)](https://bstats.org/plugin/bukkit/PlotHider/6412)

## What is PlotHider?

PlotHider is an official PlotSquared addon that hides plots from other players. A hidden plot looks like an empty hole, and players who can't see it can't enter it.

![A hidden plot, seen by another player](https://i.imgur.com/yP6Now7.png)

## Downloads

Releases are available on [Modrinth](https://modrinth.com/plugin/plothider).

## Requirements

- A Paper or Spigot server on 1.21.11 or newer
- [PlotSquared](https://www.spigotmc.org/resources/77506/)
- [ProtocolLib](https://github.com/dmulloy2/ProtocolLib/releases). Minecraft 26.3 and newer need the `dev-build` release, 5.4.0 does not work there.

## Usage

Stand on your plot and run `/plot flag set hide true`. Use `/plot flag remove hide` to show it again.

- The owner and trusted players can always see and enter the plot.
- Members added with `/plot add` can only do so while the owner is online.
- Everyone else is kept out, and moved to the road if they are inside when the plot is hidden.

## Permissions

| Permission | Description | Default |
|---|---|---|
| `plots.plothider.bypass` | See and enter hidden plots | Operators |

## Support

If you have any questions or need help with something, please join our Discord server:

[![Join us on Discord](https://discordapp.com/api/guilds/268444645527126017/widget.png?style=banner2)](https://discord.gg/intellectualsites)

## Contributing

Found a bug or want to suggest a feature? Open an issue on the [issue tracker](https://github.com/IntellectualSites/plothider/issues). Pull requests are welcome.

Building PlotHider requires Java 25 or newer. Run `./gradlew build`, the plugin is then located in `build/libs`.

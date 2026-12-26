# StrengthPhone X — early prototype

Target: Minecraft Java 1.21.11, Fabric, Java 21.

## What this starter currently includes
- Press **P** to open a dark, premium-style phone interface.
- Home, Messages, Contacts and Settings screens.
- Messages screen sends a private message through the server's normal `/msg <player> <message>` command.
- The screen is non-pausing, so multiplayer worlds keep running.

## Important limitations
This is an **early source prototype**, not a finished Strength SMP phone replacement.
- It does not yet include a custom 3D held phone item/model.
- It does not intercept incoming private messages into an in-phone inbox.
- Calls, camera, gallery, music, player location sharing, custom cases and wallpapers are not implemented yet.
- Server support depends on the server allowing the vanilla `/msg` command.
- The source has not been compiled or tested in a live Minecraft instance in this environment.

## Build
1. Install a Java 21 JDK.
2. Install Gradle 9.x, or open this folder in IntelliJ IDEA and let it import the Gradle project.
3. Run `gradle build`.
4. The mod jar will be in `build/libs/`.
5. Install Fabric Loader for Minecraft 1.21.11 and put the jar plus Fabric API in your `mods` folder.

For multiplayer, install the mod on the client. This prototype sends `/msg` using the server's normal command system, so it does not require the server to install this mod.

## Version notes
The project targets Fabric Loader 0.18.4, Fabric API 0.141.7+1.21.11 and Yarn mappings 1.21.11+build.4. Change these only if you intentionally target another game version.

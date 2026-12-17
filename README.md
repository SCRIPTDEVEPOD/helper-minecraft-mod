# HELPER

HELPER is a server-side Fabric mod for Minecraft 26.2. It provides owner-authorized automation modes for the worker accounts `godzillaz` and `rg`.

## Verified compatibility

- Minecraft Java Edition 26.2
- Fabric Loader 0.20.1
- Fabric Loom 1.19.7
- Fabric API 0.161.2+26.2
- Official Mojang mappings
- Java 25

The machine included Java 8 only. A portable Eclipse Temurin JDK 25 was downloaded into `jdk25/` for builds.

## Build

Set `JAVA_HOME` to the Java 25 JDK and run:

```bat
gradlew.bat build
```

The mod JAR is written to `build/libs/helper-1.0.0.jar`.

## Install

Place the JAR in the server or integrated-server `mods` directory. Install Fabric Loader 0.20.1, Fabric API 0.161.2+26.2, and Minecraft 26.2.

HELPER is server-side; every worker account still uses a normal Minecraft client. It cannot control an offline client or bypass Minecraft authentication and server permissions.

## Controls

Press `H` to open the dark HELPER menu. It appears under **Options > Controls** as the HELPER key category.

The menu provides worker cards for `godzillaz` and `rg`, live online/mode status, individual mode buttons, set-both-idle and set-both-guard actions, and a status refresh button. All menu actions use HELPER's client/server packet protocol; the mod does not send slash commands. The server verifies that the sender is `Autienova` before changing worker modes.

For multiplayer, install HELPER on the dedicated server and each client that uses the menu. Both sides need Fabric Loader 0.20.1 and Minecraft 26.2. The menu reports when the connected server does not have HELPER installed. The mod cannot control players who are offline or control a server that does not run the mod.

Mode behavior:

- `idle`: no automation
- `follow`: remains near the owner
- `gather`: collects nearby item entities into the worker inventory
- `mine`: breaks whitelisted natural block types nearby
- `patrol`: rotates around the owner
- `guard`: moves toward nearby mobs and attacks them

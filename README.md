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

## Commands

All mutation commands require the in-game username `Autienova`.

- `/helper status`
- `/helper add <name>`
- `/helper remove <name>`
- `/helper mode <worker> idle`
- `/helper mode <worker> follow`
- `/helper mode <worker> gather`
- `/helper mode <worker> mine`
- `/helper mode <worker> patrol`
- `/helper mode <worker> guard`

## Controls

The HELPER category appears in Minecraft **Options > Controls**:

- `H`: show status
- `J`: set both workers idle
- `K`: set both workers to follow
- `L`: set both workers to gather
- `M`: set both workers to mine
- `P`: set both workers to patrol
- `G`: set both workers to guard

These defaults can be changed in Minecraft's Controls screen.

Mode behavior:

- `idle`: no automation
- `follow`: remains near the owner
- `gather`: collects nearby item entities into the worker inventory
- `mine`: breaks whitelisted natural block types nearby
- `patrol`: rotates around the owner
- `guard`: moves toward nearby mobs and attacks them

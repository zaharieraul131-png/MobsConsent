# Mobs Consent
NeoForge mod for Minecraft 1.21.1. Hostile mobs ask a player for permission before becoming that player's target.

## Current development status
This is an early development implementation, not a finished release. It adds the NeoForge project setup, server-side target-change interception, per-player entity/type decisions held for the current server session, a gamble decision, a reset command, a basic non-pausing client prompt, and a GitHub Actions build workflow.

Not implemented yet: persistent preferences, the final 3D mob/oak-sign split-screen design, interception of attacks/projectiles already in flight, robust simultaneous prompts for multiple players, creeper fuse safeguards beyond target acquisition, and the agreed 10/5 tick grace periods. The code has not yet been compile-tested; the workflow will report the first Gradle result.

Build with Java 21 and Gradle 8.10.2 using `gradle clean build`. Output: `build/libs/mobsconsent-0.1.0.jar`.

Command: `/mobsconsent reset`.

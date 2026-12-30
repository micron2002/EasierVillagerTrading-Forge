# EasierVillagerTrading – Forge port

Client-side Forge port targeting Minecraft 26.4.1 / Forge 68.0.4 / Java 25.

## Controls
- Left click a trade: execute one trade immediately.
- Shift-click a trade: repeat while inputs and output capacity are available (up to the configured safety limit).
- Ctrl-click a trade: keep vanilla behavior and prepare the trade.

Build with `gradle build` on JDK 25. GitHub Actions publishes the JAR as a workflow artifact.

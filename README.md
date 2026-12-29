# Rain-Autorynek

Fabric client mod scaffold for Minecraft 1.21.1 / Java 21.

## Build
Run `gradle build`. GitHub Actions also builds on every push and uploads JARs as workflow artifacts.

## Current status
This first repository commit is a project scaffold, not a finished auto-trading bot. The U key currently toggles a client-side status indicator only. It does not buy or list items yet.

AutoBuy/AutoSell must be implemented against the actual server menu behavior and tested in-game before enabling unattended transactions. Never use it where server rules prohibit automation.

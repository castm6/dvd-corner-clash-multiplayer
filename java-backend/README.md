# DVD Corner Clash Java Game Core

`GameCore.java` is the Java backend domain layer for the project. It contains real game-side logic rather than UI code:

- Player disc balances and room-ready player state
- Exact and range bet validation
- The range-based maximum-stake rule
- Shared pot payouts
- DVD wall bounce and corner-hit physics
- Normal and 500 Bounce Chance prediction rounds

The browser client remains HTML/CSS/JavaScript because it needs browser canvas rendering, input, audio, and WebSocket support. The existing `server.js` remains the live multiplayer transport during the Java migration, so the published game is not disrupted.

## Compile when a JDK is installed

```powershell
Set-Location -LiteralPath "C:\Users\marce\Documents\Codex\dvd-corner-clash-multiplayer"
javac -d java-backend\out java-backend\src\main\java\com\dvdcornerclash\GameCore.java
```

For a Java programming final, this file demonstrates the server-side rules and object model in Java. The next migration step would be exposing `GameCore` through a Java WebSocket service, replacing only `server.js` while leaving the browser UI as-is.

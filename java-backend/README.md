# DVD Corner Clash Java Game Core

This folder is the Java backend domain layer for the project. It contains real game-side logic rather than UI code:

- Player disc balances and room-ready player state
- Exact and range bet validation
- The range-based maximum-stake rule
- Shared pot payouts
- DVD wall bounce and corner-hit physics in `GameCore`
- Normal and 500 Bounce Chance prediction rounds
- Room phases, authoritative betting windows, and the 5-second start countdown in `GameRoom`
- Shop prices, cooldowns, and effect lengths in `PowerUp`
- Optional player account validation and salted PBKDF2 password verification in `AccountProfile`
- A no-library Java verification program in `GameCoreTest`

The browser client remains HTML/CSS/JavaScript because it needs browser canvas rendering, input, audio, and WebSocket support. The existing `server.js` remains the live multiplayer transport during the Java migration, so the published game is not disrupted.

## Compile when a JDK is installed

```powershell
Set-Location -LiteralPath "C:\Users\marce\Documents\Codex\dvd-corner-clash-multiplayer"
javac -d java-backend\out java-backend\src\main\java\com\dvdcornerclash\*.java java-backend\src\test\java\com\dvdcornerclash\GameCoreTest.java
java -ea -cp java-backend\out com.dvdcornerclash.GameCoreTest
```

For a Java programming final, these classes demonstrate the server-side rules and object model in Java. The next migration step would be exposing `GameRoom` and `GameCore` through a Java WebSocket service, replacing only `server.js` while leaving the browser UI as-is.

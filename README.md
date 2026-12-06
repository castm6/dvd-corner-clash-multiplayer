# DVD Corner Clash

Room-code multiplayer DVD arcade game for the Handshake multiplayer challenge.

## Play Online

[Launch DVD Corner Clash](https://dvd-corner-clash-multiplayer.onrender.com/)

## Included

- Unlimited-player prediction rooms: bet `discs` on an exact corner bounce or a range from 1-500.
- Shared pot: exact predictions receive two payout shares and range predictions receive one.
- Two-player DVD Pong: top player uses `A` / `D`; bottom player uses left/right arrows; spectators can join a room and watch.
- Server-authoritative rooms, balances, pots, ball position, scores, and results.
- A Java game-core module for player balances, bets, payout rules, and DVD bounce/corner physics in `java-backend/`.

## Java Backend

The browser experience intentionally stays HTML, CSS, and JavaScript because it renders the canvas, plays audio, and handles browser input. The Java portion is the backend game-rules layer in [java-backend/README.md](java-backend/README.md). It models players, bets, shared pots, the range-stake limit, payouts, wall bounces, and corner hits in Java.

The current Node server remains the working real-time WebSocket transport, preventing a risky multiplayer regression while the game is close to submission. The Java module is designed to become the rule engine behind a future Java WebSocket server.

## Run locally

Requires Node.js 20+.

The easiest option on Windows is to double-click `Start DVD Corner Clash.cmd`. A visible `DVD Corner Clash Server` window should open first, followed by the game in your normal browser. Keep the server window open while playing. Do not use ChatGPT's in-app browser for `localhost`; it is isolated from your computer's local server.

If an older game window is still running, double-click `Run Fixed DVD Corner Clash.cmd` instead. It starts the current build on private port `3002` and opens that version automatically.

```powershell
cd C:\Users\marce\Documents\Codex\dvd-corner-clash-multiplayer
npm start
```

Open `http://localhost:3000` in two browser windows. Create a room in the first, then join its six-character code from the second.

## Publish

This is a standard Node HTTP/WebSocket server. Deploy the whole folder to a Node-capable host such as Render, Railway, Fly.io, or a similar service. The host must run `npm start` and expose the `PORT` environment variable.

The current live build is available at [dvd-corner-clash-multiplayer.onrender.com](https://dvd-corner-clash-multiplayer.onrender.com/).

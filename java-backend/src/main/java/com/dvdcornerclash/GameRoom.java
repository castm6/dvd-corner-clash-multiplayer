package com.dvdcornerclash;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A backend room model. It owns the prediction round state but leaves rendering
 * and socket transport to the browser/server adapter.
 */
public final class GameRoom {
    public enum Phase { LOBBY, BETTING, COUNTDOWN, LIVE, RESULTS }

    private final String code;
    private final String hostId;
    private final Map<String, GameCore.Player> players = new LinkedHashMap<>();
    private Phase phase = Phase.LOBBY;
    private GameCore.PredictionRound prediction;
    private long bettingClosesAt;
    private long countdownEndsAt;
    private int resolvedAtBounce;

    public GameRoom(String code, GameCore.Player host) {
        this.code = code;
        this.hostId = host.id();
        addPlayer(host);
    }

    public String code() { return code; }
    public String hostId() { return hostId; }
    public Phase phase() { return phase; }
    public Collection<GameCore.Player> players() { return players.values(); }
    public GameCore.PredictionRound prediction() { return prediction; }
    public int resolvedAtBounce() { return resolvedAtBounce; }

    public void addPlayer(GameCore.Player player) {
        if (phase != Phase.LOBBY) throw new IllegalStateException("Players join before betting opens.");
        players.put(player.id(), player);
    }

    public void openPredictionBetting(GameCore.Mode mode, GameCore.Ball firstBall, long nowMillis) {
        if (phase != Phase.LOBBY) throw new IllegalStateException("Round already in progress.");
        prediction = new GameCore.PredictionRound(mode, firstBall);
        players.values().forEach(prediction::addPlayer);
        bettingClosesAt = nowMillis + 20_000L;
        phase = Phase.BETTING;
    }

    public void lockBet(GameCore.Bet bet) {
        if (phase != Phase.BETTING) throw new IllegalStateException("Betting is closed.");
        prediction.placeBet(bet);
    }

    /** Advances betting, countdown, and physics based on a single server clock. */
    public Map<String, Integer> tick(long nowMillis, double deltaSeconds) {
        if (phase == Phase.BETTING && nowMillis >= bettingClosesAt) {
            phase = Phase.COUNTDOWN;
            countdownEndsAt = nowMillis + 5_000L;
            return Map.of();
        }
        if (phase == Phase.COUNTDOWN && nowMillis >= countdownEndsAt) {
            phase = Phase.LIVE;
            return Map.of();
        }
        if (phase != Phase.LIVE) return Map.of();

        Map<String, Integer> payouts = prediction.tick(deltaSeconds);
        if (prediction.isResolved()) {
            phase = Phase.RESULTS;
            resolvedAtBounce = prediction.bounces();
        }
        return payouts;
    }

    public int bettingSecondsRemaining(long nowMillis) {
        return phase == Phase.BETTING ? secondsRemaining(bettingClosesAt, nowMillis) : 0;
    }

    public int countdownSecondsRemaining(long nowMillis) {
        return phase == Phase.COUNTDOWN ? Math.max(1, secondsRemaining(countdownEndsAt, nowMillis)) : 0;
    }

    private static int secondsRemaining(long deadline, long now) {
        return Math.max(0, (int) Math.ceil((deadline - now) / 1_000.0));
    }
}

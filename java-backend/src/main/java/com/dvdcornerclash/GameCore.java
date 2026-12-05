package com.dvdcornerclash;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server-side game rules for DVD Corner Clash. This class is deliberately
 * framework-free so it can be used by a WebSocket server, REST service, or a
 * desktop Java project without changing the game rules.
 */
public final class GameCore {
    public static final int ARENA_WIDTH = 1000;
    public static final int ARENA_HEIGHT = 620;
    public static final int STARTING_DISCS = 100;
    public static final int MAX_DISCS = 9999;

    private GameCore() { }

    public enum Mode { NORMAL_CALL, CHANCE_500, PONG, DERBY, CORNER_DEFENSE }

    public record Ball(double x, double y, double width, double height, double vx, double vy) {
        public Ball withVelocity(double nextVx, double nextVy) {
            return new Ball(x, y, width, height, nextVx, nextVy);
        }
    }

    public record BounceResult(Ball ball, int wallBounces, boolean hitCorner) { }

    public record Bet(String playerId, int fromBounce, int toBounce, int stake) {
        public boolean isExact() { return fromBounce == toBounce; }
        public boolean wins(int hitBounce) {
            return hitBounce >= fromBounce && hitBounce <= toBounce;
        }
        public int rangeSize() { return toBounce - fromBounce + 1; }
    }

    public static final class Player {
        private final String id;
        private final String name;
        private int discs;

        public Player(String name) {
            this(UUID.randomUUID().toString(), name, STARTING_DISCS);
        }

        public Player(String id, String name, int discs) {
            this.id = id;
            this.name = name;
            this.discs = clamp(discs, 0, MAX_DISCS);
        }

        public String id() { return id; }
        public String name() { return name; }
        public int discs() { return discs; }

        /** Attempts to pay a cost without allowing a negative disc balance. */
        public boolean spendDiscs(int amount) {
            if (amount < 0 || amount > discs) return false;
            discs -= amount;
            return true;
        }

        /** Awards game currency while keeping the balance inside the game's cap. */
        public void awardDiscs(int amount) {
            if (amount > 0) discs = clamp(discs + amount, 0, MAX_DISCS);
        }

        private void addDiscs(int amount) {
            discs = clamp(discs + amount, 0, MAX_DISCS);
        }
    }

    public static final class PredictionRound {
        private final Mode mode;
        private final Map<String, Player> players = new HashMap<>();
        private final List<Bet> bets = new ArrayList<>();
        private Ball ball;
        private int bounces;
        private boolean resolved;

        public PredictionRound(Mode mode, Ball ball) {
            if (mode != Mode.NORMAL_CALL && mode != Mode.CHANCE_500) {
                throw new IllegalArgumentException("Prediction rounds require a prediction mode.");
            }
            this.mode = mode;
            this.ball = ball;
        }

        public void addPlayer(Player player) { players.put(player.id(), player); }
        public Ball ball() { return ball; }
        public int bounces() { return bounces; }
        public int pot() { return bets.stream().mapToInt(Bet::stake).sum(); }
        public boolean isResolved() { return resolved; }

        public void placeBet(Bet bet) {
            Player player = requirePlayer(bet.playerId());
            if (resolved || bet.fromBounce() < 1 || bet.toBounce() < bet.fromBounce()) {
                throw new IllegalArgumentException("That bet is not valid for this round.");
            }
            if (bets.stream().anyMatch(existing -> existing.playerId().equals(bet.playerId()))) {
                throw new IllegalStateException("Each player may lock one bet per round.");
            }
            if (bet.stake() < 1 || bet.stake() > maxStake(player, bet.rangeSize())) {
                throw new IllegalArgumentException("Stake exceeds this range's limit.");
            }
            if (!player.spendDiscs(bet.stake())) throw new IllegalArgumentException("Not enough discs.");
            bets.add(bet);
        }

        /** Advances the real DVD path and returns the completed payout map on a corner hit. */
        public Map<String, Integer> tick(double seconds) {
            if (resolved) return Map.of();
            BounceResult result = advance(ball, seconds);
            ball = result.ball();
            bounces += result.wallBounces();
            boolean forcedChanceCorner = mode == Mode.CHANCE_500 && bounces >= 500;
            if (!result.hitCorner() && !forcedChanceCorner) return Map.of();
            resolved = true;
            return payWinners(bounces);
        }

        private Map<String, Integer> payWinners(int hitBounce) {
            List<Bet> winners = bets.stream().filter(bet -> bet.wins(hitBounce)).toList();
            if (winners.isEmpty()) return Map.of();
            int pot = pot();
            int totalWinningStake = winners.stream().mapToInt(Bet::stake).sum();
            Map<String, Integer> payouts = new HashMap<>();
            for (Bet winner : winners) {
                int payout = Math.max(1, Math.round((float) pot * winner.stake() / totalWinningStake));
                requirePlayer(winner.playerId()).awardDiscs(payout);
                payouts.put(winner.playerId(), payout);
            }
            return Map.copyOf(payouts);
        }

        private Player requirePlayer(String playerId) {
            Player player = players.get(playerId);
            if (player == null) throw new IllegalArgumentException("Unknown player.");
            return player;
        }
    }

    /** Range bets are safer, so their allowed stake falls as the called range grows. */
    public static int maxStake(Player player, int rangeSize) {
        if (rangeSize <= 14) return player.discs();
        double fraction = Math.max(0.12, 0.88 - ((rangeSize - 15) * 0.005));
        return Math.max(1, Math.min(player.discs() - Math.min(100, player.discs() / 3),
                (int) Math.floor(player.discs() * fraction)));
    }

    /** Advances a DVD rectangle using wall collision, preserving its real angle. */
    public static BounceResult advance(Ball start, double seconds) {
        double x = start.x(), y = start.y(), vx = start.vx(), vy = start.vy();
        double remaining = Math.max(0, seconds);
        int bounces = 0;
        boolean corner = false;
        while (remaining > 0.000001) {
            double maxX = ARENA_WIDTH - start.width();
            double maxY = ARENA_HEIGHT - start.height();
            double tx = vx > 0 ? (maxX - x) / vx : (0 - x) / vx;
            double ty = vy > 0 ? (maxY - y) / vy : (0 - y) / vy;
            double hitTime = Math.min(tx >= 0 ? tx : Double.POSITIVE_INFINITY,
                    ty >= 0 ? ty : Double.POSITIVE_INFINITY);
            if (!Double.isFinite(hitTime) || hitTime > remaining) {
                x += vx * remaining;
                y += vy * remaining;
                break;
            }
            x += vx * hitTime;
            y += vy * hitTime;
            remaining -= hitTime;
            boolean hitX = Math.abs(tx - hitTime) < 0.00001;
            boolean hitY = Math.abs(ty - hitTime) < 0.00001;
            x = clamp(x, 0, maxX);
            y = clamp(y, 0, maxY);
            if (hitX) vx *= -1;
            if (hitY) vy *= -1;
            if (hitX || hitY) bounces++;
            if (hitX && hitY) { corner = true; break; }
        }
        return new BounceResult(new Ball(x, y, start.width(), start.height(), vx, vy), bounces, corner);
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
}

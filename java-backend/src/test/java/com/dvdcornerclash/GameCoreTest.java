package com.dvdcornerclash;

/** Simple no-library checks that can run with `java -ea` after compilation. */
public final class GameCoreTest {
    private GameCoreTest() { }

    public static void main(String[] args) {
        testStakeLimitFallsForWideRanges();
        testBetPaysFromSharedPot();
        testRoomUsesFiveSecondCountdown();
        testAccountPasswordVerification();
        System.out.println("All DVD Corner Clash Java checks passed.");
    }

    private static void testStakeLimitFallsForWideRanges() {
        GameCore.Player player = new GameCore.Player("P1", "Player", 100);
        require(GameCore.maxStake(player, 1) == 100, "Exact calls should allow an all-in bet.");
        require(GameCore.maxStake(player, 100) < 100, "Wide ranges must limit the stake.");
    }

    private static void testBetPaysFromSharedPot() {
        GameCore.Player caller = new GameCore.Player("P1", "Caller", 100);
        GameCore.PredictionRound round = new GameCore.PredictionRound(GameCore.Mode.NORMAL_CALL,
                new GameCore.Ball(0, 0, 100, 60, 250, 175));
        round.addPlayer(caller);
        round.placeBet(new GameCore.Bet("P1", 1, 10, 10));
        require(caller.discs() == 90, "Locking a bet should remove its stake.");
    }

    private static void testRoomUsesFiveSecondCountdown() {
        GameCore.Player host = new GameCore.Player("HOST", "Host", 100);
        GameRoom room = new GameRoom("DEMO", host);
        room.openPredictionBetting(GameCore.Mode.CHANCE_500,
                new GameCore.Ball(100, 100, 120, 66, 300, 200), 1_000L);
        room.tick(21_000L, 0);
        require(room.phase() == GameRoom.Phase.COUNTDOWN, "Betting should enter the start countdown.");
        require(room.countdownSecondsRemaining(21_000L) == 5, "Countdown must begin at five seconds.");
    }

    private static void testAccountPasswordVerification() {
        AccountProfile account = AccountProfile.register("corner_player", "Corner Player", "safe-password".toCharArray());
        require(account.verifies("safe-password".toCharArray()), "An account must accept its own password.");
        require(!account.verifies("wrong-password".toCharArray()), "An account must reject a wrong password.");
        require(account.displayName().equals("Corner Player"), "The account must retain its display name.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

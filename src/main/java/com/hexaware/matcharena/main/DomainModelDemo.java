package com.hexaware.matcharena.main;

import com.hexaware.matcharena.entity.CasualStrategy;
import com.hexaware.matcharena.entity.EloRatingCalculator;
import com.hexaware.matcharena.entity.LeaderboardEntry;
import com.hexaware.matcharena.entity.Match;
import com.hexaware.matcharena.entity.MatchFormationResult;
import com.hexaware.matcharena.entity.MatchParticipant;
import com.hexaware.matcharena.entity.MatchResult;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.MatchmakingStrategy;
import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.entity.RankedStrategy;
import com.hexaware.matcharena.entity.RatingCalculator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Offline console demonstration of the Sprint 2 OOP domain model.
 * Showcases entity creation, domain behaviour, MatchmakingStrategy polymorphism,
 * and encapsulation/validation rule enforcement without any database connection.
 */
public class DomainModelDemo {

    public static void main(String[] args) {
        runDemo();
    }

    public static void runDemo() {
        System.out.println("============================================================");
        System.out.println("  MATCH ARENA - SPRINT 2 DOMAIN MODEL CONSOLE DEMO");
        System.out.println("============================================================");

        demonstrateEntitiesAndDomainMethods();
        demonstrateStrategyPolymorphism();
        demonstrateValidationRuleViolations();

        System.out.println("\n============================================================");
        System.out.println("  Sprint 2 Domain Model Demo Completed Successfully");
        System.out.println("============================================================");
    }

    private static void demonstrateEntitiesAndDomainMethods() {
        System.out.println("\n[1] Entity Creation & Domain Behaviour (No Database)");
        System.out.println("------------------------------------------------------------");

        LocalDateTime now = LocalDateTime.now();
        Player p1 = new Player(101, "apex_knight", "apex@matcharena.io", "NA",
                1480, 12, 5, "ONLINE", now.minusDays(10), now);
        Player p2 = new Player(102, "nova_striker", "nova@matcharena.io", "NA",
                1510, 15, 7, "ONLINE", now.minusDays(8), now);

        RatingCalculator elo = new EloRatingCalculator();
        int winnerDelta = elo.calculateRatingDelta(p1.getSkillRating(), p2.getSkillRating(), true);
        int loserDelta = Math.abs(elo.calculateRatingDelta(p2.getSkillRating(), p1.getSkillRating(), false));

        p1.recordWin(winnerDelta);
        p2.recordLoss(loserDelta);

        System.out.println("Updated Winner: " + p1.getUsername()
                + " | Rating=" + p1.getSkillRating() + " (+" + winnerDelta + ")"
                + " | WinRate=" + p1.getWinRate() + "% | Eligible=" + p1.isEligibleToQueue());
        System.out.println("Updated Loser : " + p2.getUsername()
                + " | Rating=" + p2.getSkillRating() + " (-" + loserDelta + ")"
                + " | WinRate=" + p2.getWinRate() + "%");

        Match match = new Match(1, "RANKED", "NA", "PENDING", now.minusMinutes(12), null, now.minusMinutes(12));
        match.startMatch();
        match.completeMatch(now);
        System.out.println("Match Lifecycle: ID=" + match.getMatchId()
                + " | Status=" + match.getStatus()
                + " | Duration=" + match.getDurationSeconds() + "s");

        MatchResult result = new MatchResult(1, match.getMatchId(), p1.getPlayerId(), p2.getPlayerId(),
                16, 11, (int) match.getDurationSeconds(), now);
        result.validate();
        System.out.println("MatchResult: Winner=" + result.getWinnerId()
                + " | ScoreMargin=" + result.getScoreMargin()
                + " | Valid=" + result.isValid());

        LeaderboardEntry entry = new LeaderboardEntry(1, p1.getPlayerId(), 1,
                p1.getWins(), p1.getLosses(), 0.0, p1.getSkillRating(), now);
        entry.recalculateWinRate();
        System.out.println("LeaderboardEntry: Rank=#" + entry.getRankPosition()
                + " | WinRate=" + entry.getWinRate() + "% | Rating=" + entry.getSkillRating());
    }

    private static void demonstrateStrategyPolymorphism() {
        System.out.println("\n[2] Polymorphism: RankedStrategy vs CasualStrategy on Same Queue");
        System.out.println("------------------------------------------------------------");

        LocalDateTime now = LocalDateTime.now();
        List<MatchmakingQueue> sharedQueue = List.of(
                new MatchmakingQueue(1, 201, "NA", 1500, now.minusSeconds(10), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 202, "NA", 1540, now.minusSeconds(15), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 203, "NA", 1475, now.minusSeconds(20), "WAITING", "RANKED"),
                new MatchmakingQueue(4, 204, "NA", 1525, now.minusSeconds(25), "WAITING", "RANKED"),
                new MatchmakingQueue(5, 205, "NA", 1780, now.minusSeconds(10), "WAITING", "RANKED"),
                new MatchmakingQueue(6, 206, "NA", 1620, now.minusSeconds(5), "WAITING", "CASUAL"),
                new MatchmakingQueue(7, 207, "NA", 1710, now.minusSeconds(12), "WAITING", "CASUAL"),
                new MatchmakingQueue(8, 208, "NA", 1840, now.minusSeconds(20), "WAITING", "CASUAL")
        );

        List<MatchmakingStrategy> strategies = List.of(
                new RankedStrategy(),
                new CasualStrategy()
        );

        for (MatchmakingStrategy strategy : strategies) {
            List<MatchFormationResult> formed = strategy.formMatches(sharedQueue, now);
            System.out.println("Strategy: " + strategy.getStrategyName()
                    + " (baseBand=+/-" + strategy.getBaseSkillBand()
                    + ", maxBand=+/-" + strategy.getMaxSkillBand() + ")"
                    + " -> Matches Formed: " + formed.size());

            for (MatchFormationResult res : formed) {
                System.out.println("  -> " + res);
                for (MatchParticipant mp : res.getParticipants()) {
                    System.out.println("     Participant playerId=" + mp.getPlayerId() + " team=" + mp.getTeam());
                }
            }
        }
    }

    private static void demonstrateValidationRuleViolations() {
        System.out.println("\n[3] Encapsulation & Rule Violations (Without Database)");
        System.out.println("------------------------------------------------------------");

        List<Runnable> invalidActions = new ArrayList<>();
        invalidActions.add(() -> new Player().setSkillRating(-50));
        invalidActions.add(() -> new Player().setUsername("ab"));
        invalidActions.add(() -> new Player().setEmail("invalid-email"));
        invalidActions.add(() -> new Player().setStatus("UNKNOWN_STATUS"));
        invalidActions.add(() -> new MatchmakingQueue().setPreferredMode("TOURNAMENT"));
        invalidActions.add(() -> {
            LocalDateTime t = LocalDateTime.now();
            new Match(1, "RANKED", "NA", "IN_PROGRESS", t, t.minusMinutes(5), t);
        });
        invalidActions.add(() -> new MatchResult(1, 1, 10, 10, 5, 3, 120, LocalDateTime.now()));
        invalidActions.add(() -> new LeaderboardEntry().setWinRate(125.5));

        int violationCount = 0;
        for (Runnable action : invalidActions) {
            try {
                action.run();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                violationCount++;
                System.out.println("  [Blocked Rule #" + violationCount + "] "
                        + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }
        }
        System.out.println("Total rule violations prevented by encapsulation: " + violationCount);
    }
}

package games.slots;

import core.Game;
import core.Player;
import core.RNG;
import core.Wallet;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Slots implements Game {
    @Override
    public String name() { return "Slots (3-Reel)"; }

    @Override
    public void explainRules() {
        System.out.println("""
            Slots (3x1):
            - Choose a bet; spin 3 reels. Center row is the payline.
            Symbols & payouts (multiplier):
              7 7 7 ......... 20x
              BAR BAR BAR ... 10x
              CHERRY x3 ..... 5x
              Any 2 CHERRY .. 2x
              Any 1 CHERRY .. 1x
            """);
    }

    private int readBet(Scanner in, Wallet w, int min, int max) {
        max = Math.min(max, w.balance());
        if (max < min) { System.out.println("Insufficient funds."); return 0; }
        while (true) {
            System.out.printf("Bet (%d–%d): ", min, max);
            String s = in.nextLine().trim();
            try {
                int b = Integer.parseInt(s);
                if (b < min || b > max) { System.out.printf("Between %d and %d.%n", min, max); continue; }
                if (!w.canBet(b)) { System.out.println("You can't afford that."); continue; }
                return b;
            } catch (NumberFormatException e) { System.out.println("Invalid number."); }
        }
    }

    private String spinOne(RNG rng) {
        // Weighted symbols
        // Weights: CHERRY 5, BAR 3, SEVEN 1, LEMON 6, ORANGE 6  => 21 total
        int roll = rng.nextInt(21);
        if (roll < 5) return "CHERRY";
        if (roll < 8) return "BAR";
        if (roll < 9) return "7";
        if (roll < 15) return "LEMON";
        return "ORANGE";
    }

    private int payoutMultiplier(String a, String b, String c) {
        int cherries = 0;
        if (a.equals("CHERRY")) cherries++;
        if (b.equals("CHERRY")) cherries++;
        if (c.equals("CHERRY")) cherries++;

        if (a.equals("7") && b.equals("7") && c.equals("7")) return 20;
        if (a.equals("BAR") && b.equals("BAR") && c.equals("BAR")) return 10;
        if (cherries == 3) return 5;
        if (cherries == 2) return 2;
        if (cherries == 1) return 1;
        return 0;
    }

    @Override
    public void play(Player player, RNG rng, Scanner in) {
        Wallet w = player.wallet();
        final int MIN = 1, MAX = 1000;
        int bet = readBet(in, w, MIN, MAX);
        if (bet <= 0) return;
        w.debit(bet);

        List<String> reels = new ArrayList<>();
        for (int i = 0; i < 3; i++) reels.add(spinOne(rng));
        System.out.println("| " + reels.get(0) + " | " + reels.get(1) + " | " + reels.get(2) + " |");

        int mult = payoutMultiplier(reels.get(0), reels.get(1), reels.get(2));
        if (mult > 0) {
            int win = bet * mult;
            System.out.printf("Win! Multiplier %dx, payout %d.%n", mult, win);
            w.credit(bet + win);
        } else {
            System.out.println("No win.");
        }
    }
}

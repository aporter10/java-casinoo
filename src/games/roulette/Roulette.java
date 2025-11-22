package games.roulette;

import core.Game;
import core.Player;
import core.RNG;
import core.Wallet;

import java.util.Scanner;

public class Roulette implements Game {
    @Override
    public String name() { return "Roulette"; }

    @Override
    public void explainRules() {
        System.out.println("""
            Roulette (single-zero):
            Bets:
              1) Red / Black (1:1)
              2) Odd / Even (1:1)
              3) 1-18 / 19-36 (1:1)
              4) Dozen: 1-12 / 13-24 / 25-36 (2:1)
              5) Single Number (0–36) (35:1)
            Note: 0 is green; it makes even-money bets lose.
            """);
    }

    private int readBet(Scanner in, Wallet w, int min, int max) {
        max = Math.min(max, w.balance());
        if (max < min) { System.out.println("Insufficient funds."); return 0; }
        while (true) {
            System.out.printf("Bet amount (%d–%d): ", min, max);
            String s = in.nextLine().trim();
            try {
                int b = Integer.parseInt(s);
                if (b < min || b > max) { System.out.printf("Between %d and %d.%n", min, max); continue; }
                if (!w.canBet(b)) { System.out.println("You can't afford that."); continue; }
                return b;
            } catch (NumberFormatException e) { System.out.println("Invalid number."); }
        }
    }

    private int readChoice(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.printf("%s (%d-%d): ", prompt, min, max);
            String s = in.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) { System.out.printf("Between %d and %d.%n", min, max); continue; }
                return v;
            } catch (NumberFormatException e) { System.out.println("Invalid number."); }
        }
    }

    private boolean isRed(int n) {
        // standard roulette red numbers
        int[] reds = {1,3,5,7,9,12,14,16,18,19,21,23,25,27,30,32,34,36};
        for (int r: reds) if (n==r) return true;
        return false;
    }

    @Override
    public void play(Player player, RNG rng, Scanner in) {
        Wallet w = player.wallet();
        final int MIN = 5, MAX = 5000;
        System.out.println("""
            Choose bet type:
            1) Red/Black
            2) Odd/Even
            3) Low/High (1-18 / 19-36)
            4) Dozen (1-12 / 13-24 / 25-36)
            5) Single Number (0-36)
            """);
        int type = readChoice(in, "Type", 1, 5);
        int bet = readBet(in, w, MIN, MAX);
        if (bet <= 0) return;
        w.debit(bet);

        int winning = rng.nextIntInclusive(0, 36);
        System.out.println("Ball lands on " + winning + (winning==0 ? " (GREEN)" :
                (isRed(winning) ? " (RED)" : " (BLACK)")));

        boolean win = false;
        int mult = 0;

        switch (type) {
            case 1 -> { // red/black
                int rb = readChoice(in, "1=Red, 2=Black", 1, 2);
                if (winning == 0) win = false;
                else {
                    boolean red = isRed(winning);
                    win = (rb == 1 && red) || (rb == 2 && !red);
                }
                mult = 1;
            }
            case 2 -> { // odd/even
                int oe = readChoice(in, "1=Odd, 2=Even", 1, 2);
                if (winning == 0) win = false;
                else {
                    boolean odd = (winning % 2 == 1);
                    win = (oe == 1 && odd) || (oe == 2 && !odd);
                }
                mult = 1;
            }
            case 3 -> { // low/high
                int lh = readChoice(in, "1=1-18, 2=19-36", 1, 2);
                if (winning == 0) win = false;
                else {
                    boolean low = (winning >= 1 && winning <= 18);
                    win = (lh == 1 && low) || (lh == 2 && !low);
                }
                mult = 1;
            }
            case 4 -> { // dozen
                int dz = readChoice(in, "1=1-12, 2=13-24, 3=25-36", 1, 3);
                if (winning == 0) win = false;
                else {
                    if (dz == 1) win = (winning >= 1 && winning <= 12);
                    if (dz == 2) win = (winning >= 13 && winning <= 24);
                    if (dz == 3) win = (winning >= 25 && winning <= 36);
                }
                mult = 2;
            }
            case 5 -> { // single number
                int pick = readChoice(in, "Number 0-36", 0, 36);
                win = (winning == pick);
                mult = 35;
            }
        }

        if (win) {
            int payout = bet * mult;
            System.out.printf("Win! Payout %d.%n", payout);
            w.credit(bet + payout);
        } else {
            System.out.println("Lose.");
        }
    }
}

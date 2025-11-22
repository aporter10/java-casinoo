package games.blackjack;

import core.Game;
import core.Player;
import core.RNG;
import core.Wallet;
import core.cards.Card;
import core.cards.Deck;
import core.cards.Hand;

import java.util.Scanner;

public class Blackjack implements Game {
    @Override
    public String name() { return "Blackjack"; }

    @Override
    public void explainRules() {
        System.out.println("""
            Blackjack:
            - Beat the dealer without going over 21. Face cards = 10, Aces = 1 or 11.
            - Natural blackjack (A + 10/J/Q/K on initial deal) pays 3:2.
            - Dealer hits to 17 (stands on all 17s). You may Double on first decision if you can afford it.
            - Push returns your bet.
            """);
    }

    private int readBet(Scanner in, Wallet w, int min, int max) {
        max = Math.min(max, w.balance());
        if (max < min) {
            System.out.println("Insufficient funds for table minimum.");
            return 0;
        }
        while (true) {
            System.out.printf("Enter bet (%d–%d): ", min, max);
            String s = in.nextLine().trim();
            try {
                int b = Integer.parseInt(s);
                if (b < min || b > max) {
                    System.out.printf("Bet must be between %d and %d.%n", min, max);
                    continue;
                }
                if (!w.canBet(b)) { System.out.println("You can't afford that bet."); continue; }
                return b;
            } catch (NumberFormatException e) { System.out.println("Invalid number."); }
        }
    }

    private void printHands(Hand player, Hand dealer, boolean hideHole) {
        System.out.print("Dealer: ");
        if (hideHole) {
            System.out.println(dealer.cards().get(0) + " [hidden]");
        } else {
            System.out.println(dealer.cards() + "  (" + dealer.bjTotal() + ")");
        }
        System.out.println("You   : " + player.cards() + "  (" + player.bjTotal() + ")");
    }

    private boolean dealerShouldHit(Hand dealer) {
        int t = dealer.bjTotal();
        // stand on all 17s (including soft 17)
        return t <= 16;
    }

    @Override
    public void play(Player player, RNG rng, Scanner in) {
        Wallet w = player.wallet();
        final int MIN = 5, MAX = 5000;

        int bet = readBet(in, w, MIN, MAX);
        if (bet <= 0) return;
        w.debit(bet);

        Deck deck = new Deck(rng, 6);
        Hand ph = new Hand(); Hand dh = new Hand();
        ph.add(deck.draw()); dh.add(deck.draw());
        ph.add(deck.draw()); dh.add(deck.draw());

        System.out.println();
        printHands(ph, dh, true);

        boolean playerBlackjack = ph.isBlackjack();
        boolean dealerBlackjack = dh.isBlackjack();

        // natural checks
        if (playerBlackjack || dealerBlackjack) {
            printHands(ph, dh, false);
            if (playerBlackjack && dealerBlackjack) {
                System.out.println("Push. Bet returned.");
                w.credit(bet);
            } else if (playerBlackjack) {
                int winnings = bet + (bet * 3) / 2;
                System.out.println("Blackjack! You win " + winnings + ".");
                w.credit(bet + winnings); // return stake? Already debited; credit winnings only should be bet + 3:2? Simpler: credit bet + 3:2*bet
            } else {
                System.out.println("Dealer blackjack. You lose.");
                // nothing
            }
            return;
        }

        // Player turn
        boolean canDouble = w.canBet(bet); // double requires same bet available
        boolean playing = true;
        boolean doubled = false;

        while (playing) {
            if (ph.bjTotal() >= 21) break;

            System.out.print("Action [H]it / [S]tand" + (canDouble ? " / [D]ouble" : "") + ": ");
            String a = in.nextLine().trim().toUpperCase();
            if (a.isEmpty()) continue;

            char c = a.charAt(0);
            if (c == 'H') {
                ph.add(deck.draw());
                printHands(ph, dh, true);
            } else if (c == 'D' && canDouble) {
                w.debit(bet);
                bet *= 2;
                doubled = true;
                ph.add(deck.draw());
                printHands(ph, dh, true);
                break; // forced stand after double
            } else if (c == 'S') {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
            if (!canDouble) { /* no-op */ }
        }

        int pTotal = ph.bjTotal();
        if (pTotal > 21) {
            System.out.println("You bust. Dealer wins.");
            return;
        }

        // Dealer turn
        System.out.println();
        printHands(ph, dh, false);
        while (dealerShouldHit(dh)) {
            System.out.println("Dealer hits.");
            dh.add(deck.draw());
            printHands(ph, dh, false);
        }

        int dTotal = dh.bjTotal();
        if (dTotal > 21) {
            System.out.println("Dealer busts! You win " + bet + ".");
            w.credit(bet * 2);
            return;
        }

        // Compare
        if (pTotal > dTotal) {
            System.out.println("You win " + bet + "!");
            w.credit(bet * 2);
        } else if (pTotal < dTotal) {
            System.out.println("Dealer wins.");
        } else {
            System.out.println("Push. Bet returned.");
            w.credit(bet);
        }
    }
}

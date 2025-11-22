import core.Game;
import core.Player;
import core.RNG;
import core.Wallet;

import games.blackjack.Blackjack;
import games.roulette.Roulette;
import games.slots.Slots;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class App {

    // ---------- UI helpers ----------
    private static final String DIV = "────────────────────────────────────────────────────────";
    private static void banner() {
        System.out.println();
        System.out.println(DIV);
        System.out.println("             J A V A    M I N I – C A S I N O");
        System.out.println(DIV);
    }

    private static void pause(Scanner in) {
        System.out.print("\nPress ENTER to continue...");
        in.nextLine();
    }

    private static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.printf("%s (%d–%d): ", prompt, min, max);
            try {
                String line = in.nextLine().trim();
                int val = Integer.parseInt(line);
                if (val < min || val > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private static String readNonEmpty(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String s = in.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Please enter something non-empty.");
        }
    }

    // ---------- Menus ----------
    private static int mainMenu(Scanner in, Player player) {
        System.out.println();
        System.out.printf("Player: %s  |  Balance: %d%n", player.name(), player.wallet().balance());
        System.out.println(DIV);
        System.out.println("1) Play a game");
        System.out.println("2) Cashier (buy-in / cash-out)");
        System.out.println("3) Profile");
        System.out.println("4) Settings");
        System.out.println("5) Quit");
        System.out.println(DIV);
        return readInt(in, "Choose", 1, 5);
    }

    private static int gameMenu(Scanner in, List<Game> games) {
        System.out.println();
        System.out.println("Games:");
        for (int i = 0; i < games.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, games.get(i).name());
        }
        System.out.printf("%d) Back%n", games.size() + 1);
        return readInt(in, "Choose a game", 1, games.size() + 1);
    }

    private static void cashier(Scanner in, Player player) {
        Wallet w = player.wallet();
        System.out.println();
        System.out.println("Cashier");
        System.out.println(DIV);
        System.out.printf("Current balance: %d%n", w.balance());
        System.out.println("1) Buy-in (add funds)");
        System.out.println("2) Cash-out (withdraw funds)");
        System.out.println("3) Back");
        int c = readInt(in, "Choose", 1, 3);
        switch (c) {
            case 1 -> {
                int amt = readInt(in, "Amount to add", 1, 1_000_000);
                w.credit(amt);
                System.out.printf("Added %d. New balance: %d%n", amt, w.balance());
            }
            case 2 -> {
                int max = w.balance();
                if (max <= 0) {
                    System.out.println("Balance is 0. Nothing to cash out.");
                    return;
                }
                int amt = readInt(in, "Amount to withdraw", 1, max);
                w.debit(amt);
                System.out.printf("Withdrew %d. New balance: %d%n", amt, w.balance());
            }
            default -> { /* back */ }
        }
    }

    private static void profile(Scanner in, Player player) {
        System.out.println();
        System.out.println("Profile");
        System.out.println(DIV);
        System.out.printf("Name: %s%n", player.name());
        System.out.printf("Balance: %d%n", player.wallet().balance());
        // If you track per-game stats in Player, print them here.
        // Example (pseudo): player.stats().forEach((g, s) -> System.out.println(g + ": " + s));
        pause(in);
    }

    private static void settings(Scanner in, RNG rng, Player player) {
        System.out.println();
        System.out.println("Settings");
        System.out.println(DIV);
        System.out.println("1) Change player name");
        System.out.println("2) Set RNG seed");
        System.out.println("3) Back");
        int c = readInt(in, "Choose", 1, 3);
        switch (c) {
            case 1 -> {
                String newName = readNonEmpty(in, "Enter new player name");
                player.setName(newName);
                System.out.printf("Name updated to %s%n", player.name());
            }
            case 2 -> {
                long seed;
                while (true) {
                    System.out.print("Enter numeric seed: ");
                    String s = in.nextLine().trim();
                    try {
                        seed = Long.parseLong(s);
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number. Try again.");
                    }
                }
                rng.setSeed(seed);
                System.out.println("RNG seed set. Spins/deals now reproducible.");
            }
            default -> { /* back */ }
        }
    }

    private static void runGameSession(Scanner in, Game game, Player player, RNG rng) {
        System.out.println();
        System.out.println(DIV);
        System.out.printf("Entering: %s%n", game.name());
        System.out.println(DIV);

        boolean explained = false;
        boolean inSession = true;
        while (inSession) {
            System.out.printf("%nBalance: %d%n", player.wallet().balance());
            System.out.println("1) Play round");
            System.out.println("2) Rules");
            System.out.println("3) Change table (back)");
            int c = readInt(in, "Choose", 1, 3);
            switch (c) {
                case 1 -> {
                    // Each game will prompt for bets & handle resolution internally
                    game.play(player, rng, in); // <-- See note below about signature
                }
                case 2 -> {
                    game.explainRules();
                    explained = true;
                }
                case 3 -> inSession = false;
            }
        }
        System.out.printf("%nLeaving: %s%n", game.name());
    }

    // ---------- Entry ----------
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        banner();

        // Welcome / create player
        String name = readNonEmpty(in, "Enter player name");
        int buyIn = readInt(in, "Starting chips", 100, 100_000);
        Player player = new Player(name, new Wallet(buyIn));
        RNG rng = new RNG();

        // Register games
        List<Game> games = new ArrayList<>();
        games.add(new Blackjack());
        games.add(new Roulette());
        games.add(new Slots());

        // Main loop
        boolean running = true;
        while (running) {
            banner();
            int choice = mainMenu(in, player);
            switch (choice) {
                case 1 -> {
                    int gchoice = gameMenu(in, games);
                    if (gchoice == games.size() + 1) break; // back
                    Game game = games.get(gchoice - 1);
                    runGameSession(in, game, player, rng);
                }
                case 2 -> cashier(in, player);
                case 3 -> profile(in, player);
                case 4 -> settings(in, rng, player);
                case 5 -> {
                    running = false;
                    System.out.println("\nThanks for playing! Goodbye.");
                }
            }
        }

        in.close();
    }
}

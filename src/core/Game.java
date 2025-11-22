package core;

import java.util.Scanner;

public interface Game {
    String name();
    void explainRules();
    void play(Player player, RNG rng, Scanner in);
}

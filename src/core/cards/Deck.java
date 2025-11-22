package core.cards;

import core.RNG;
import java.util.ArrayList;
import java.util.List;

public class Deck {
    private final List<Card> cards = new ArrayList<>();
    private int idx = 0;

    // decks = number of 52-card decks to combine
    public Deck(RNG rng, int decks) {
        for (int d = 0; d < decks; d++) {
            for (Suit s : Suit.values()) {
                for (Rank r : Rank.values()) {
                    cards.add(new Card(s, r));
                }
            }
        }
        // Fisher-Yates shuffle using RNG
        for (int i = cards.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            Card tmp = cards.get(i);
            cards.set(i, cards.get(j));
            cards.set(j, tmp);
        }
    }

    public boolean has(int n) { return idx + n <= cards.size(); }
    public Card draw() { return cards.get(idx++); }
    public int remaining() { return cards.size() - idx; }
}

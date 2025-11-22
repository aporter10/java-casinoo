package core.cards;

import java.util.ArrayList;
import java.util.List;

public class Hand {
    private final List<Card> cards = new ArrayList<>();

    public void add(Card c) { cards.add(c); }
    public List<Card> cards() { return cards; }

    // Blackjack total with flexible aces (A = 11 or 1)
    public int bjTotal() {
        int sum = 0, aces = 0;
        for (Card c : cards) {
            sum += c.blackjackValue();
            if (c.rank == Rank.ACE) aces++;
        }
        while (sum > 21 && aces > 0) { sum -= 10; aces--; }
        return sum;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && bjTotal() == 21;
    }

    @Override
    public String toString() { return cards.toString(); }
}

package core;

public class Wallet {
    private int balance;

    public Wallet(int starting) {
        this.balance = Math.max(0, starting);
    }

    public int balance() {
        return balance;
    }

    public boolean canBet(int amount) {
        return amount > 0 && amount <= balance;
    }

    public void credit(int amount) {
        if (amount > 0) balance += amount;
    }

    public void debit(int amount) {
        if (amount > 0 && amount <= balance) balance -= amount;
    }
}

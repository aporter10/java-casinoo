package core;

public class Player {
    private String name;
    private final Wallet wallet;

    public Player(String name, Wallet wallet) {
        this.name = name;
        this.wallet = wallet;
    }

    public String name() {
        return name;
    }

    public void setName(String newName) {
        if (newName != null && !newName.isBlank()) {
            this.name = newName.trim();
        }
    }

    public Wallet wallet() {
        return wallet;
    }
}

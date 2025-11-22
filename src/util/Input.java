package util;

import java.util.Scanner;

public final class Input {
    private Input() {}

    public static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.printf("%s (%d–%d): ", prompt, min, max);
            String s = in.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) {
                    System.out.printf("Enter between %d and %d.%n", min, max);
                } else {
                    return v;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    public static String readNonEmpty(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String s = in.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Please enter something non-empty.");
        }
    }
}

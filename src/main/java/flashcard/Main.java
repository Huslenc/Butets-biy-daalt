package flashcard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main entry point for the Flashcard CLI application.
 */
public class Main {

    private static final String HELP_TEXT =
        "Usage: flashcard <cards-file> [options]\n"
        
        + "\nOptions:\n"
        + "  --help                     Тусламжийн мэдээлэл харуулах\n"
        + "  --order <order>            Зохион байгуулалтын төрөл (default: random)\n"
        + "                             [random, worst-first, recent-mistakes-first]\n"
        + "  --repetitions <num>        Нэг картыг хэдэн удаа зөв хариулах (default: 1)\n"
        + "  --invertCards              Асуулт, хариултыг сольж харуулна (default: false)\n";

    /**
     * Application entry point.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        // --help check (any position)
        for (String arg : args) {
            if (arg.equals("--help") || arg.equals("-h")) {
                System.out.println(HELP_TEXT);
                return;
            }
        }

        if (args.length < 1) {
            System.err.println("Алдаа: cards файлын нэрийг оруулна уу.");
            System.err.println(HELP_TEXT);
            System.exit(1);
        }

        // Parse arguments
        String cardsFile = args[0];
        String order = "random";
        int repetitions = 1;
        boolean invertCards = false;

        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--order":
                    if (i + 1 >= args.length) {
                        System.err.println("Алдаа: --order-ын утгыг оруулна уу.");
                        System.exit(1);
                    }
                    order = args[++i];
                    break;
                case "--repetitions":
                    if (i + 1 >= args.length) {
                        System.err.println("Алдаа: --repetitions-ын утгыг оруулна уу.");
                        System.exit(1);
                    }
                    try {
                        repetitions = Integer.parseInt(args[++i]);
                    } catch (NumberFormatException e) {
                        System.err.println("Алдаа: --repetitions тоо байх ёстой.");
                        System.exit(1);
                    }
                    break;
                case "--invertCards":
                    invertCards = true;
                    break;
                default:
                    System.err.println("Алдаа: үл мэдэгдэх сонголт: " + args[i]);
                    System.err.println(HELP_TEXT);
                    System.exit(1);
            }
        }

        // Validate order
        List<String> validOrders = List.of("random", "worst-first", "recent-mistakes-first");
        if (!validOrders.contains(order)) {
            System.err.println("Алдаа: буруу --order утга: '" + order + "'");
            System.err.println("Зөв сонголтууд: " + String.join(", ", validOrders));
            System.exit(1);
        }

        // Load cards
        CardLoader loader = new CardLoader();
        List<FlashCard> cards;
        try {
            cards = loader.load(cardsFile);
        } catch (IOException e) {
            System.err.println("Файл уншихад алдаа гарлаа: " + e.getMessage());
            System.exit(1);
            return;
        }

        if (cards.isEmpty()) {
            System.err.println("Файлд карт олдсонгүй: " + cardsFile);
            System.exit(1);
        }

        System.out.println("=== Flashcard систем ===");
        System.out.println(cards.size() + " карт ачааллаа.\n");

        // Set up organizer
        CardOrganizer organizer;
        RecentMistakesFirstSorter recentSorter = null;

        switch (order) {
            case "worst-first":
                organizer = new WorstFirstSorter();
                break;
            case "recent-mistakes-first":
                recentSorter = new RecentMistakesFirstSorter();
                organizer = recentSorter;
                break;
            default:
                organizer = new RandomSorter();
                break;
        }

        // Achievement tracker
        AchievementTracker achievements = new AchievementTracker();

        // Track correct counts per card
        Map<FlashCard, Integer> correctCounts = new HashMap<>();
        for (FlashCard card : cards) {
            correctCounts.put(card, 0);
        }

        Scanner scanner = new Scanner(System.in);
        List<FlashCard> remaining = new ArrayList<>(cards);
        int roundNumber = 1;

        while (!remaining.isEmpty()) {
            System.out.println("===============================");
            System.out.println("Тойрог " + roundNumber + " | Үлдсэн карт: " + remaining.size());
            System.out.println("===============================\n");

            if (recentSorter != null) {
                recentSorter.clearMistakes();
            }

            List<FlashCard> roundCards = organizer.organize(remaining);
            achievements.startRound();

            for (FlashCard card : roundCards) {
                String questionText = invertCards ? card.getAnswer() : card.getQuestion();
                String answerText = invertCards ? card.getQuestion() : card.getAnswer();

                System.out.println("Асуулт: " + questionText);
                System.out.print("Таны хариулт: ");

                long startTime = System.currentTimeMillis();
                String userAnswer = scanner.nextLine().trim();
                long elapsed = System.currentTimeMillis() - startTime;
                double elapsedSeconds = elapsed / 1000.0;

                boolean correct = userAnswer.equalsIgnoreCase(answerText);

                if (correct) {
                    card.recordCorrect();
                    correctCounts.put(card, correctCounts.get(card) + 1);
                    System.out.println(">> Зов! (" + String.format("%.1f", elapsedSeconds) + "с)\n");
                } else {
                    card.recordIncorrect();
                    System.out.println(">> Буруу. Зов хариулт: " + answerText + "\n");
                    if (recentSorter != null) {
                        recentSorter.addMistake(card);
                    }
                }

                achievements.recordAnswer(card, correct, elapsedSeconds);
            }

            achievements.endRound();

            // Remove cards that met repetition requirement
            remaining.clear();
            for (FlashCard card : cards) {
                if (correctCounts.get(card) < repetitions) {
                    remaining.add(card);
                }
            }

            roundNumber++;
        }

        System.out.println("===============================");
        System.out.println("Баяр хургэе! Бух картыг давлаа!");
        System.out.println("===============================");

        List<String> earned = achievements.getEarned();
        if (!earned.isEmpty()) {
            System.out.println("\nТаны амжилтууд:");
            for (String a : earned) {
                System.out.println("  " + a);
            }
        }
    }
}

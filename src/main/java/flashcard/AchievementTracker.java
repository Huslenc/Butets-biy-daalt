package flashcard;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks and evaluates achievements during a flashcard session.
 */
public class AchievementTracker {

    private static final double SPEED_THRESHOLD_SECONDS = 5.0;
    private static final int REPEAT_THRESHOLD = 5;
    private static final int CONFIDENT_THRESHOLD = 3;

    private boolean allCorrectThisRound;
    private final List<String> earned = new ArrayList<>();

    /**
     * Called at the start of each round to reset round-level tracking.
     */
    public void startRound() {
        allCorrectThisRound = true;
    }

    /**
     * Called after each answer to update achievement state.
     *
     * @param card          the card that was answered
     * @param correct       whether the answer was correct
     * @param elapsedSeconds time taken to answer in seconds
     */
    public void recordAnswer(FlashCard card, boolean correct, double elapsedSeconds) {
        if (!correct) {
            allCorrectThisRound = false;
        }

        // SPEED achievement: answered in under 5 seconds
        if (correct && elapsedSeconds < SPEED_THRESHOLD_SECONDS) {
            awardOnce("⚡ SPEED: 5 секундэд багтаан хариуллаа!");
        }

        // REPEAT achievement: answered this card more than 5 times total
        if (card.getTotalAnswered() > REPEAT_THRESHOLD) {
            awardOnce("🔁 REPEAT: Нэг картад 5-аас олон удаа хариуллаа!");
        }

        // CONFIDENT achievement: at least 3 correct answers on this card
        if (card.getCorrectCount() >= CONFIDENT_THRESHOLD) {
            awardOnce("💪 CONFIDENT: Нэг картыг дор хаяж 3 удаа зөв хариуллаа!");
        }
    }

    /**
     * Call at the end of each round to check round-level achievements.
     */
    public void endRound() {
        if (allCorrectThisRound) {
            awardOnce("🎉 CORRECT: Энэ тойрогт бүх карт зөв хариуллаа!");
        }
    }

    private void awardOnce(String achievement) {
        if (!earned.contains(achievement)) {
            earned.add(achievement);
            System.out.println("\n🏆 Амжилт олов: " + achievement);
        }
    }

    /**
     * Returns all earned achievements.
     *
     * @return list of earned achievement strings
     */
    public List<String> getEarned() {
        return new ArrayList<>(earned);
    }
}

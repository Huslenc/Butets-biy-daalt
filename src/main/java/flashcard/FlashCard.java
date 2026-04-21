package flashcard;

/**
 * Represents a single flashcard with a question and answer.
 */
public class FlashCard {
    private final String question;
    private final String answer;
    private int correctCount;
    private int incorrectCount;
    private int totalAnswered;

    /**
     * Constructs a FlashCard with a question and answer.
     *
     * @param question the question side of the card
     * @param answer   the answer side of the card
     */
    public FlashCard(String question, String answer) {
        this.question = question;
        this.answer = answer;
        this.correctCount = 0;
        this.incorrectCount = 0;
        this.totalAnswered = 0;
    }

    /**
     * Returns the question.
     *
     * @return question string
     */
    public String getQuestion() {
        return question;
    }

    /**
     * Returns the answer.
     *
     * @return answer string
     */
    public String getAnswer() {
        return answer;
    }

    /**
     * Returns correct answer count.
     *
     * @return correct count
     */
    public int getCorrectCount() {
        return correctCount;
    }

    /**
     * Returns incorrect answer count.
     *
     * @return incorrect count
     */
    public int getIncorrectCount() {
        return incorrectCount;
    }

    /**
     * Returns total answered count.
     *
     * @return total answered
     */
    public int getTotalAnswered() {
        return totalAnswered;
    }

    /**
     * Records a correct answer.
     */
    public void recordCorrect() {
        correctCount++;
        totalAnswered++;
    }

    /**
     * Records an incorrect answer.
     */
    public void recordIncorrect() {
        incorrectCount++;
        totalAnswered++;
    }

    @Override
    public String toString() {
        return "FlashCard{question='" + question + "', answer='" + answer + "'}";
    }
}

package flashcard;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads flashcards from a text file.
 *
 * <p>File format: each card is two lines — first line is the question,
 * second line is the answer. Cards are separated by a blank line.
 *
 * <p>Example:
 * <pre>
 * What is the capital of Mongolia?
 * Ulaanbaatar
 *
 * What language do Mongolians speak?
 * Mongolian
 * </pre>
 */
public class CardLoader {

    /**
     * Loads flashcards from the given file path.
     *
     * @param filePath path to the cards file
     * @return list of loaded FlashCards
     * @throws IOException if the file cannot be read
     */
    public List<FlashCard> load(String filePath) throws IOException {
        List<FlashCard> cards = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            String question = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    question = null;
                    continue;
                }

                if (question == null) {
                    question = line;
                } else {
                    cards.add(new FlashCard(question, line));
                    question = null;
                }
            }
        }

        return cards;
    }
}

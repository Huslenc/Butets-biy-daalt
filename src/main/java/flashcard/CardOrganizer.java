package flashcard;

import java.util.List;

/**
 * Interface for organizing/sorting flashcards before a study round.
 */
public interface CardOrganizer {

    /**
     * Sorts or reorders the given list of flashcards.
     *
     * @param cards the list of cards to organize
     * @return a reordered list of flashcards
     */
    List<FlashCard> organize(List<FlashCard> cards);
}

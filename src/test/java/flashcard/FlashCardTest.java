package flashcard;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the flashcard system.
 */
class FlashCardTest {

    @Test
    void testFlashCardCreation() {
        FlashCard card = new FlashCard("Q", "A");
        assertEquals("Q", card.getQuestion());
        assertEquals("A", card.getAnswer());
        assertEquals(0, card.getCorrectCount());
        assertEquals(0, card.getIncorrectCount());
    }

    @Test
    void testRecordCorrect() {
        FlashCard card = new FlashCard("Q", "A");
        card.recordCorrect();
        assertEquals(1, card.getCorrectCount());
        assertEquals(1, card.getTotalAnswered());
    }

    @Test
    void testRecordIncorrect() {
        FlashCard card = new FlashCard("Q", "A");
        card.recordIncorrect();
        assertEquals(1, card.getIncorrectCount());
        assertEquals(1, card.getTotalAnswered());
    }

    @Test
    void testRandomSorterReturnsSameCards() {
        FlashCard c1 = new FlashCard("Q1", "A1");
        FlashCard c2 = new FlashCard("Q2", "A2");
        List<FlashCard> cards = Arrays.asList(c1, c2);

        RandomSorter sorter = new RandomSorter();
        List<FlashCard> result = sorter.organize(cards);

        assertEquals(2, result.size());
        assertTrue(result.contains(c1));
        assertTrue(result.contains(c2));
    }

    @Test
    void testWorstFirstSorter() {
        FlashCard good = new FlashCard("Easy", "A");
        FlashCard bad = new FlashCard("Hard", "B");

        bad.recordIncorrect();
        bad.recordIncorrect();
        bad.recordIncorrect();
        good.recordCorrect();

        WorstFirstSorter sorter = new WorstFirstSorter();
        List<FlashCard> result = sorter.organize(Arrays.asList(good, bad));

        assertEquals(bad, result.get(0));
        assertEquals(good, result.get(1));
    }

    @Test
    void testRecentMistakesFirstSorter() {
        FlashCard c1 = new FlashCard("Q1", "A1");
        FlashCard c2 = new FlashCard("Q2", "A2");
        FlashCard c3 = new FlashCard("Q3", "A3");

        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        sorter.addMistake(c3);

        List<FlashCard> result = sorter.organize(Arrays.asList(c1, c2, c3));

        assertEquals(c3, result.get(0));
        assertTrue(result.contains(c1));
        assertTrue(result.contains(c2));
    }

    @Test
    void testRecentMistakesPreservesInternalOrder() {
        FlashCard c1 = new FlashCard("Q1", "A1");
        FlashCard c2 = new FlashCard("Q2", "A2");
        FlashCard c3 = new FlashCard("Q3", "A3");
        FlashCard c4 = new FlashCard("Q4", "A4");

        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        sorter.addMistake(c1);
        sorter.addMistake(c3);

        // Input order: c1, c2, c3, c4
        List<FlashCard> result = sorter.organize(Arrays.asList(c1, c2, c3, c4));

        // Mistakes first: c1, c3 (original order preserved)
        assertEquals(c1, result.get(0));
        assertEquals(c3, result.get(1));
        // Then non-mistakes: c2, c4
        assertEquals(c2, result.get(2));
        assertEquals(c4, result.get(3));
    }

    @Test
    void testClearMistakes() {
        FlashCard c1 = new FlashCard("Q1", "A1");
        RecentMistakesFirstSorter sorter = new RecentMistakesFirstSorter();
        sorter.addMistake(c1);
        sorter.clearMistakes();

        FlashCard c2 = new FlashCard("Q2", "A2");
        List<FlashCard> result = sorter.organize(Arrays.asList(c1, c2));

        // After clearing, no mistakes, original order preserved
        assertEquals(c1, result.get(0));
        assertEquals(c2, result.get(1));
    }
}

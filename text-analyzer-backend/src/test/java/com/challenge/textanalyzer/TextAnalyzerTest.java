
package com.challenge.textanalyzer;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

import static org.junit.jupiter.api.Assertions.*;

class TextAnalyzerTest {

    @Test
    void shouldCountWordsAndSentencesCorrectly() {

        TextAnalyzer analyzer = new TextAnalyzer();

        Map<String, Object> result = analyzer.analyze("Hi! Hi? hi.");

        assertEquals(3, result.get("words"));
        assertEquals(3, result.get("sentences"));
        assertEquals(1, result.get("uniqueWords"));
        assertEquals("hi", result.get("longestWord"));
    }
    @Test
    void shouldSortWordsAlphabeticallyWhenCountsAreTied() {

        TextAnalyzer analyzer = new TextAnalyzer();

        Map<String, Object> result = analyzer.analyze("banana apple cherry");

        List<Map<String, Object>> topWords =
                (List<Map<String, Object>>) result.get("topWords");

        assertEquals("apple", topWords.get(0).get("word"));
        assertEquals("banana", topWords.get(1).get("word"));
        assertEquals("cherry", topWords.get(2).get("word"));
    }
    @Test
    void shouldExcludeStopWordsFromTopWords() {

        TextAnalyzer analyzer = new TextAnalyzer();

        Map<String, Object> result =
                analyzer.analyze("the cat cat is happy", true);

        List<Map<String, Object>> topWords =
                (List<Map<String, Object>>) result.get("topWords");

        assertEquals(5, result.get("words"));
        assertEquals(4, result.get("uniqueWords"));

        assertEquals("cat", topWords.get(0).get("word"));
        assertEquals(2L, topWords.get(0).get("count"));

        assertFalse(topWords.stream()
                .anyMatch(word -> word.get("word").equals("the")
                        || word.get("word").equals("is")));
    }
}

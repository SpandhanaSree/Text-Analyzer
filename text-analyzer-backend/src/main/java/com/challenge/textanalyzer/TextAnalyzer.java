
package com.challenge.textanalyzer;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class TextAnalyzer {

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "is", "are", "was", "were",
            "and", "or", "but", "in", "on", "at", "to",
            "of", "for", "with", "this", "that"
    );

    public Map<String, Object> analyze(String text) {

        List<String> words = new ArrayList<>();

        Matcher matcher = Pattern.compile("[\\p{L}\\p{N}]+")
                .matcher(text.toLowerCase(Locale.ROOT));

        while (matcher.find()) {
            words.add(matcher.group());
        }

        int characters = text.length();
        int wordCount = words.size();

        int sentences = 0;
        Matcher sentenceMatcher = Pattern.compile("[.,!?]+")
                .matcher(text);

        while (sentenceMatcher.find()) {
            sentences++;
        }

        int uniqueWords = new HashSet<>(words).size();

        String longestWord = words.stream()
                .max(Comparator.comparingInt(String::length))
                .orElse("");

        int readingTimeSeconds = (int) Math.ceil(wordCount * 60.0 / 200);

        Map<String, Long> frequency = words.stream()
                .collect(Collectors.groupingBy(
                        word -> word,
                        Collectors.counting()
                ));

        List<Map<String, Object>> topWords = frequency.entrySet()
                .stream()
                .sorted(
                        Map.Entry.<String, Long>comparingByValue()
                                .reversed()
                                .thenComparing(Map.Entry.comparingByKey())
                )
                .limit(5)
                .map(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("word", entry.getKey());
                    item.put("count", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("characters", characters);
        result.put("words", wordCount);
        result.put("sentences", sentences);
        result.put("uniqueWords", uniqueWords);
        result.put("longestWord", longestWord);
        result.put("readingTimeSeconds", readingTimeSeconds);
        result.put("topWords", topWords);

        return result;
    }

    public Map<String, Object> analyze(String text, boolean excludeStopWords) {

        Map<String, Object> result = analyze(text);

        List<String> words = new ArrayList<>();

        Matcher matcher = Pattern.compile("[\\p{L}\\p{N}]+")
                .matcher(text.toLowerCase(Locale.ROOT));

        while (matcher.find()) {
            String word = matcher.group();

            if (!excludeStopWords || !STOP_WORDS.contains(word)) {
                words.add(word);
            }
        }

        Map<String, Long> frequency = words.stream()
                .collect(Collectors.groupingBy(
                        word -> word,
                        Collectors.counting()
                ));

        List<Map<String, Object>> topWords = frequency.entrySet()
                .stream()
                .sorted(
                        Map.Entry.<String, Long>comparingByValue()
                                .reversed()
                                .thenComparing(Map.Entry.comparingByKey())
                )
                .limit(5)
                .map(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("word", entry.getKey());
                    item.put("count", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        result.put("topWords", topWords);

        return result;
    }
}

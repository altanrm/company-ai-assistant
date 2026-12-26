package com.altanarmagan.assistant;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Loads the company documents and finds the paragraphs that match a question. */
public class DocumentSearch {

    // Common words that don't help to find the right paragraph
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "is", "are", "was", "be", "do", "does", "can", "could", "how", "what", "when",
            "where", "who", "which", "for", "to", "of", "in", "on", "at", "by", "my", "i", "we", "you",
            "it", "and", "or", "with", "long", "much", "many", "take", "there", "if", "get");

    private final List<Paragraph> paragraphs = new ArrayList<>();

    /** Reads every .txt file in the folder and splits it into paragraphs (separated by empty lines). */
    public void loadFolder(Path folder) throws IOException {
        List<Path> files;
        try (Stream<Path> list = Files.list(folder)) {
            files = list.filter(p -> p.toString().endsWith(".txt")).sorted().toList();
        }
        for (Path file : files) {
            String content = Files.readString(file);
            for (String part : content.split("\\R\\s*\\R")) {
                String text = part.strip();
                if (!text.isEmpty()) {
                    paragraphs.add(new Paragraph(file.getFileName().toString(), text));
                }
            }
        }
    }

    public int size() {
        return paragraphs.size();
    }

    /** Returns up to `limit` paragraphs that share the most words with the question, best first. */
    public List<Paragraph> search(String question, int limit) {
        Set<String> questionWords = words(question);
        List<Paragraph> found = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();

        for (Paragraph paragraph : paragraphs) {
            Set<String> paragraphWords = words(paragraph.text());
            int score = 0;
            for (String word : questionWords) {
                if (paragraphWords.contains(word)) {
                    score++;
                }
            }
            if (score > 0) {
                // insert so that the list stays sorted by score (higher first)
                int i = 0;
                while (i < scores.size() && scores.get(i) >= score) {
                    i++;
                }
                found.add(i, paragraph);
                scores.add(i, score);
            }
        }
        return found.subList(0, Math.min(limit, found.size()));
    }

    /** Splits text into lowercase words, drops stop words and a plural "s" ("refunds" -> "refund"). */
    static Set<String> words(String text) {
        Set<String> result = new HashSet<>();
        for (String word : text.toLowerCase().split("[^a-z0-9]+")) {
            if (word.length() < 2 || STOP_WORDS.contains(word)) {
                continue;
            }
            if (word.length() > 3 && word.endsWith("s")) {
                word = word.substring(0, word.length() - 1);
            }
            result.add(word);
        }
        return result;
    }
}

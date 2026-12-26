package com.altanarmagan.assistant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentSearchTest {

    private DocumentSearch search;

    @BeforeEach
    void setUp() throws Exception {
        search = new DocumentSearch();
        search.loadFolder(Path.of("docs"));
    }

    @Test
    void loadsAllDocuments() {
        assertEquals(19, search.size());
    }

    @Test
    void findsTheRefundParagraph() {
        List<Paragraph> result = search.search("How long does a refund to a credit card take?", 3);
        assertFalse(result.isEmpty());
        assertEquals("returns-and-refunds.txt", result.get(0).source());
        assertTrue(result.get(0).text().startsWith("Refund timing"));
    }

    @Test
    void findsTheRemoteWorkParagraph() {
        List<Paragraph> result = search.search("How many days can I work remotely?", 3);
        assertTrue(result.get(0).text().startsWith("Remote work"));
    }

    @Test
    void returnsNothingForAnUnrelatedQuestion() {
        assertTrue(search.search("What is the weather in Paris?", 3).isEmpty());
    }

    @Test
    void wordsIgnoresStopWordsAndPlurals() {
        assertEquals(Set.of("refund", "card", "work"), DocumentSearch.words("How do refunds to the card work?"));
    }
}

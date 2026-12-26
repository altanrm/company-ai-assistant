package com.altanarmagan.assistant;

import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {

    public static void main(String[] args) throws Exception {
        DocumentSearch search = new DocumentSearch();
        search.loadFolder(Path.of("docs"));
        System.out.println("Loaded " + search.size() + " paragraphs from the company documents.");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("\nQuestion (or 'exit'): ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String question = scanner.nextLine().strip();
            if (question.equalsIgnoreCase("exit")) {
                break;
            }
            if (question.isEmpty()) {
                continue;
            }

            List<Paragraph> matches = search.search(question, 3);
            if (matches.isEmpty()) {
                System.out.println("I couldn't find anything about this in the company documents.");
                continue;
            }

            for (Paragraph p : matches) {
                System.out.println("- " + p.text());
            }
            System.out.println("Sources: " + String.join(", ", sources(matches)));
        }
    }

    private static Set<String> sources(List<Paragraph> paragraphs) {
        Set<String> names = new LinkedHashSet<>();
        for (Paragraph p : paragraphs) {
            names.add(p.source());
        }
        return names;
    }
}

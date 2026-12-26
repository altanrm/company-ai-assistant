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

        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        String model = System.getenv().getOrDefault("CLAUDE_MODEL", "claude-haiku-5-5");
        ClaudeClient claude = null;
        if (apiKey != null && !apiKey.isBlank()) {
            claude = new ClaudeClient(apiKey, model);
            System.out.println("Answers come from Claude (" + model + ").");
        } else {
            System.out.println("ANTHROPIC_API_KEY is not set, so I will only show the matching paragraphs.");
        }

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

            if (claude != null) {
                try {
                    System.out.println(claude.ask(question, matches));
                } catch (Exception e) {
                    System.out.println("Something went wrong with the Claude API: " + e.getMessage());
                }
            } else {
                for (Paragraph p : matches) {
                    System.out.println("- " + p.text());
                }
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

package com.altanarmagan.assistant;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Loads the company documents. */
public class DocumentSearch {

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
}

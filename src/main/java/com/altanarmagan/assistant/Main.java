package com.altanarmagan.assistant;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws Exception {
        DocumentSearch search = new DocumentSearch();
        search.loadFolder(Path.of("docs"));
        System.out.println("Loaded " + search.size() + " paragraphs from the company documents.");
    }
}

package com.altanarmagan.assistant;

/** One paragraph from a company document, with the name of the file it came from. */
public record Paragraph(String source, String text) {
}

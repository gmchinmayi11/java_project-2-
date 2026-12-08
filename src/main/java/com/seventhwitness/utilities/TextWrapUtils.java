package com.seventhwitness.utilities;

import java.util.ArrayList;
import java.util.List;

/**
 * Word-wrapping utility for multi-line documents, dialogue, and journal entries in jME BitmapText.
 */
public final class TextWrapUtils {
    private TextWrapUtils() {}

    public static String wrap(String text, int maxCharsPerLine) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String[] paragraphs = text.split("\\n", -1);
        StringBuilder result = new StringBuilder();
        for (int p = 0; p < paragraphs.length; p++) {
            if (p > 0) {
                result.append('\n');
            }
            List<String> lines = wrapParagraph(paragraphs[p], maxCharsPerLine);
            for (int i = 0; i < lines.size(); i++) {
                if (i > 0) {
                    result.append('\n');
                }
                result.append(lines.get(i));
            }
        }
        return result.toString();
    }

    private static List<String> wrapParagraph(String paragraph, int maxCharsPerLine) {
        List<String> lines = new ArrayList<>();
        if (paragraph.trim().isEmpty()) {
            lines.add("");
            return lines;
        }
        String[] words = paragraph.trim().split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            if (current.length() == 0) {
                current.append(word);
            } else if (current.length() + 1 + word.length() <= maxCharsPerLine) {
                current.append(' ').append(word);
            } else {
                lines.add(current.toString());
                current = new StringBuilder(word);
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return lines;
    }
}

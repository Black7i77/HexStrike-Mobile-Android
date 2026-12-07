package com.scarface.hexstrikemobile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure text parsing. Never executes or interprets generated code. */
final class ChatMarkup {
    static final class Part {
        final boolean code, closed;
        final String language, body;
        Part(boolean code, boolean closed, String language, String body) {
            this.code = code; this.closed = closed; this.language = language; this.body = body;
        }
    }
    private static final Pattern OPEN = Pattern.compile("(?m)^ {0,3}(`{3,}|~{3,})([^\\r\\n]*)(?:\\r?\\n|$)");
    static List<Part> parse(String value) {
        List<Part> parts = new ArrayList<>();
        int pos = 0;
        Matcher open = OPEN.matcher(value);
        while (pos < value.length() && open.find(pos)) {
            if (open.start() > pos) parts.add(new Part(false, true, "", value.substring(pos, open.start())));
            String fence = open.group(1);
            String info = open.group(2).trim();
            String language = info.isEmpty() ? "" : info.split("\\s+", 2)[0];
            // Language labels are metadata only, not markup or executable content.
            language = language.replaceAll("[^a-zA-Z0-9_+.#-]", "");
            if (language.length() > 24) language = language.substring(0, 24);
            Matcher close = Pattern.compile("(?m)^ {0,3}" + fence.charAt(0) + "{" + fence.length() + ",}[ \\t]*(?:\\r?\\n|$)").matcher(value);
            int start = open.end();
            if (!close.find(start)) {
                parts.add(new Part(true, false, language, value.substring(start)));
                pos = value.length();
                break;
            }
            parts.add(new Part(true, true, language, value.substring(start, close.start())));
            pos = close.end();
        }
        if (pos < value.length()) parts.add(new Part(false, true, "", value.substring(pos)));
        return parts;
    }
}

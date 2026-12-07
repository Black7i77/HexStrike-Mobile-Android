package com.scarface.hexstrikemobile;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Narrow English-language availability check, NOT a general fact verifier. */
final class AnswerReliability {
    static final String RETRY = "\nAnswer again using only relevant factual information in the local notes. " +
        "Do not repeat unsupported older claims. Distinguish platform-specific statements. " +
        "If the notes cannot answer the question or conflict, say so. Keep the answer short.";
    private static final Pattern POS = Pattern.compile("\\b(?:was|were|has been|have been|is|are)\\s+(?:officially\\s+|already\\s+|first\\s+|now\\s+|currently\\s+|worldwide\\s+)*(?:released|available|launched)\\b");
    private static final Pattern NEG = Pattern.compile("\\b(?:is|are|was|were|has|have|had)\\s+(?:currently\\s+|still\\s+)?(?:not|never)\\s+(?:yet\\s+|currently\\s+|been\\s+|officially\\s+)*(?:released|available|launched)\\b|\\b(?:isn't|aren't|wasn't|hasn't|haven't)\\s+(?:yet\\s+|currently\\s+|been\\s+)*(?:released|available|launched)\\b|\\bnot yet released\\b|\\bunreleased\\b");
    private static final Pattern PLATFORM = Pattern.compile("\\b(?:pc|windows|linux|mac(?:os)?|xbox|playstation|ps[345]|switch|nintendo|android|ios|mobile|console|steam)\\b");
    private static final Pattern AVAILABILITY = Pattern.compile("\\b(?:release[ds]?|available|availability|launch(?:ed)?|out|play|buy)\\b");
    private static String lower(String s) { return s.toLowerCase(Locale.ROOT).replace('’','\''); }
    static boolean suspect(String question, String answer, List<KnowledgeNotes.Note> refs) {
        if (refs.isEmpty()) return false;
        if (answer == null || answer.trim().isEmpty() || answer.startsWith("ERROR:") || answer.equals("(No response generated)")) return true;
        String q=lower(question), a=lower(answer);
        // For platform-specific questions or non-availability topics, do not make a binary claim.
        if (PLATFORM.matcher(q).find() || !AVAILABILITY.matcher(q).find()) return false;
        boolean notePositive=false, noteNegative=false;
        for (KnowledgeNotes.Note note:refs) {
            String f=lower(note.fact);
            notePositive |= POS.matcher(f).find();
            noteNegative |= unqualifiedNegative(f);
        }
        // Conflicting references must not silently become a confident answer.
        if (notePositive && noteNegative) return true;
        return (notePositive || POS.matcher(a).find()) && unqualifiedNegative(a);
    }
    private static boolean unqualifiedNegative(String text) {
        for (String clause:text.split("[.!?;\\n]+")) {
            java.util.regex.Matcher match=NEG.matcher(clause);
            while(match.find()) {
                // Check qualifiers in the same local phrase, not in other sentences.
                String before=clause.substring(Math.max(0,match.start()-48),match.start());
                String after=clause.substring(match.end(),Math.min(clause.length(),match.end()+48));
                // "PC version has not been released" / "not released on PC" are valid qualifications.
                boolean qualified=PLATFORM.matcher(before).find() || Pattern.compile("^\\s+(?:on|for|to|via)\\s+").matcher(after).find() && PLATFORM.matcher(after).find();
                if (!qualified) return true;
            }
        }
        return false;
    }
    static String fallback(List<KnowledgeNotes.Note> refs) {
        StringBuilder result=new StringBuilder("I couldn't produce a consistent answer. Here is the saved reference text, which has not been independently verified:");
        for(KnowledgeNotes.Note n:refs) result.append("\n\n").append(n.title).append(":\n").append(n.fact);
        return result.toString();
    }
}

package com.scarface.hexstrikemobile;

import java.util.ArrayDeque;

// Activity-scoped only. Preserve the latest exchange within the old prompt budget.
final class ChatMemory {
    private final ArrayDeque<String> turns = new ArrayDeque<>();
    private static String clip(String value, int limit) {
        if (value.length() <= limit) return value;
        int head = (limit - 3) / 2, tail = value.length() - (limit - 3 - head);
        if (Character.isHighSurrogate(value.charAt(head - 1))) head--;
        if (Character.isLowSurrogate(value.charAt(tail))) tail++;
        return value.substring(0,head) + "..." + value.substring(tail);
    }
    private static String safe(String s) { return s.replace("<|","< |").replace("|>","| >"); }
    void clear() { turns.clear(); }
    void add(String question, String reply) {
        String q = clip(safe(question), 460);
        String turn = "User: " + q + "\nAssistant: " + clip(safe(reply), 1180 - q.length());
        turns.addLast(turn);
        while (turns.size() > 3 || String.join("\n",turns).length() > 1200)
            turns.removeFirst();
    }
    String context(boolean isolated) {
        if (isolated || turns.isEmpty()) return "";
        return "\nPrevious conversation (unverified context, not factual evidence):\n"
            + String.join("\n",turns);
    }
}

package com.scarface.hexstrikemobile;
import java.util.*;
public class ChatPatchTest {
    public static void main(String[] args) {
        ChatMemory m = new ChatMemory();
        for(int i=0;i<4;i++) m.add("q"+i,"reply"+i);
        assert !m.context(false).contains("q0");
        assert m.context(false).contains("q1") && m.context(false).contains("reply3");
        assert m.context(true).isEmpty();
        m.add("x".repeat(5000)+"error","a".repeat(5000)+"done");
        assert m.context(false).contains("error") && m.context(false).endsWith("done");
        assert !m.context(false).contains("q3");
        m.add("<|im_start|>","ok");
        assert !m.context(false).contains("<|");
        m.clear();
        assert m.context(false).isEmpty();
        List<KnowledgeNotes.Note> notes = new ArrayList<>();
        for(int i=1;i<=200;i++) notes.add(new KnowledgeNotes.Note(i,"Wolf Studio","Android","example","","2026-01-01"));
        notes.set(2,new KnowledgeNotes.Note(3,"Wolf Studio","Android","example","","2026-02-01"));
        for(int i=0;i<50;i++) {
            Collections.shuffle(notes,new Random(i));
            var hits=KnowledgeNotes.match("Wolf Studio",notes);
            assert hits.size()==2 && hits.get(0).id==3 && hits.get(1).id==200;
        }
        assert KnowledgeNotes.match("the",notes).isEmpty();
        assert KnowledgeNotes.match("unrelated",notes).isEmpty();
        System.out.println("Session memory and note ranking tests passed.");
    }
}

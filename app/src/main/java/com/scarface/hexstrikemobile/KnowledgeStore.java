package com.scarface.hexstrikemobile;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.*;

final class KnowledgeStore extends SQLiteOpenHelper {
    KnowledgeStore(Context c) { super(c.getApplicationContext(),"wolfcore-knowledge.db",null,1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,keywords TEXT NOT NULL,fact TEXT NOT NULL,source TEXT NOT NULL,date TEXT NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) { throw new IllegalStateException("Unsupported knowledge database upgrade"); }
    List<KnowledgeNotes.Note> all() {
        List<KnowledgeNotes.Note> list=new ArrayList<>();
        try(Cursor c=getReadableDatabase().query("notes",new String[]{"id","title","keywords","fact","source","date"},null,null,null,null,"id DESC")) {
            while(c.moveToNext()) list.add(new KnowledgeNotes.Note(c.getLong(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5)));
        }
        return list;
    }
    private ContentValues values(KnowledgeNotes.Note n) {
        ContentValues v=new ContentValues(); v.put("title",n.title);v.put("keywords",n.keywords);v.put("fact",n.fact);v.put("source",n.source);v.put("date",n.date);return v;
    }
    void save(KnowledgeNotes.Note n) {
        if(n.id==0) { importNotes(Collections.singletonList(n)); return; }
        if(getWritableDatabase().update("notes",values(n),"id=?",new String[]{Long.toString(n.id)})!=1) throw new IllegalArgumentException("Note no longer exists");
    }
    void importNotes(List<KnowledgeNotes.Note> items) {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(all().size()+items.size()>KnowledgeNotes.MAX_NOTES) throw new IllegalArgumentException("Knowledge limit: 200 notes. Delete unused notes first.");
            for(KnowledgeNotes.Note n:items) db.insertOrThrow("notes",null,values(n));
            db.setTransactionSuccessful();
        } finally {db.endTransaction();}
    }
    void delete(long id) {getWritableDatabase().delete("notes","id=?",new String[]{Long.toString(id)});}
}

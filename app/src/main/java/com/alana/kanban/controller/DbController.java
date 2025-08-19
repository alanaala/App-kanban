package com.alana.kanban.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.alana.kanban.model.Item;

import java.util.ArrayList;

public class DbController extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "kanban.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_ITEMS = "items";
    private static final String COL_ID = "id";
    private static final String COL_TITULO = "titulo";
    private static final String COL_DESCRICAO = "descricao";
    private static final String COL_STATUS = "status";
    private static final String COL_MEMBRO = "membro";
    private static final String COL_IMAGEM = "imagemUri";

    public DbController(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_ITEMS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITULO + " TEXT, "
                + COL_DESCRICAO + " TEXT, "
                + COL_STATUS + " TEXT, "
                + COL_MEMBRO + " TEXT, "
                + COL_IMAGEM + " TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    public long inserir(Item item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITULO, item.getTitulo());
        values.put(COL_DESCRICAO, item.getDescricao());
        values.put(COL_STATUS, item.getStatus());
        values.put(COL_MEMBRO, item.getMembro());
        values.put(COL_IMAGEM, item.getImagemUri());
        return db.insert(TABLE_ITEMS, null, values);
    }

    public ArrayList<Item> listar() {
        ArrayList<Item> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ITEMS, null, null, null, null, null, COL_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Item item = new Item();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                item.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITULO)));
                item.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRICAO)));
                item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
                item.setMembro(cursor.getString(cursor.getColumnIndexOrThrow(COL_MEMBRO)));
                item.setImagemUri(cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGEM)));
                lista.add(item);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return lista;
    }

    public void deletar(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ITEMS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}

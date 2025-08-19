package com.alana.kanban.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.alana.kanban.model.DbHelper;
import com.alana.kanban.model.Item;

import java.util.ArrayList;
import java.util.List;

public class ItemController {

    private final DbHelper dbHelper;

    public ItemController(Context context) {
        dbHelper = new DbHelper(context);
    }

    public long inserir(Item item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(DbHelper.TITULO, item.getTitulo());
            values.put(DbHelper.DESCRICAO, item.getDescricao());
            values.put(DbHelper.STATUS, item.getStatus());
            values.put(DbHelper.MEMBRO, item.getMembro());
            values.put(DbHelper.IMAGEM_URI, item.getImagemUri());
            return db.insert(DbHelper.TABLE, null, values);
        } finally {
            db.close();
        }
    }

    public int atualizar(Item item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(DbHelper.TITULO, item.getTitulo());
            values.put(DbHelper.DESCRICAO, item.getDescricao());
            values.put(DbHelper.STATUS, item.getStatus());
            values.put(DbHelper.MEMBRO, item.getMembro());
            values.put(DbHelper.IMAGEM_URI, item.getImagemUri());

            return db.update(
                    DbHelper.TABLE,
                    values,
                    DbHelper.ID + " = ?",
                    new String[]{ String.valueOf(item.getId()) }
            );
        } finally {
            db.close();
        }
    }

    public int deletar(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            return db.delete(DbHelper.TABLE, DbHelper.ID + " = ?", new String[]{ String.valueOf(id) });
        } finally {
            db.close();
        }
    }

    public List<Item> buscarPorStatus(String status) {
        List<Item> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DbHelper.TABLE,
                null,
                DbHelper.STATUS + " = ?",
                new String[]{ status },
                null, null,
                DbHelper.ID + " DESC"
        );

        try {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Item item = new Item();
                    item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.ID)));
                    item.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.TITULO)));
                    item.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.DESCRICAO)));
                    item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.STATUS)));
                    item.setMembro(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.MEMBRO)));
                    item.setImagemUri(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.IMAGEM_URI)));
                    lista.add(item);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return lista;
    }

    public Item buscarPorId(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DbHelper.TABLE,
                null,
                DbHelper.ID + " = ?",
                new String[]{ String.valueOf(id) },
                null, null, null
        );

        try {
            if (cursor != null && cursor.moveToFirst()) {
                Item item = new Item();
                item.setId(id);
                item.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.TITULO)));
                item.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.DESCRICAO)));
                item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.STATUS)));
                item.setMembro(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.MEMBRO)));
                item.setImagemUri(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.IMAGEM_URI)));
                return item;
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return null;
    }
}

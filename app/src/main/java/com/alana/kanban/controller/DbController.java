package com.alana.kanban.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.alana.kanban.model.DbHelper;
import com.alana.kanban.model.Item;

public class DbController {

    private SQLiteDatabase db;

    private DbHelper register;

    public DbController(Context context) {
        register = new DbHelper(context);
    }

    public void inserir(Item item) {

        ContentValues values = new ContentValues();
        values.put(DbHelper.TITULO, item.getTitulo());
        values.put(DbHelper.DESCRICAO, item.getDescricao());
        values.put(DbHelper.STATUS, item.getStatus());
        values.put(DbHelper.MEMBRO, item.getMembro());
        values.put(DbHelper.IMAGEM_URI, item.getImagemUri());

        db.insert(DbHelper.TABLE, null, values);

    }
}

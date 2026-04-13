package com.example.tarefasacademicas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class BancoHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME    = "tarefas.db";
    private static final int    DATABASE_VERSION = 1;

    private static final String TABLE_NAME        = "tarefas";
    private static final String COLUMN_ID         = "id";
    private static final String COLUMN_TITULO     = "titulo";
    private static final String COLUMN_DISCIPLINA = "disciplina";
    private static final String COLUMN_DATA       = "data_entrega";
    private static final String COLUMN_PRIORIDADE = "prioridade";
    private static final String COLUMN_DESCRICAO  = "descricao";
    private static final String COLUMN_CONCLUIDA  = "concluida";

    public BancoHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
                + COLUMN_ID         + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITULO     + " TEXT, "
                + COLUMN_DISCIPLINA + " TEXT, "
                + COLUMN_DATA       + " TEXT, "
                + COLUMN_PRIORIDADE + " TEXT, "
                + COLUMN_DESCRICAO  + " TEXT, "
                + COLUMN_CONCLUIDA  + " INTEGER DEFAULT 0)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long inserirTarefa(String titulo, String disciplina, String data,
                              String prioridade, String descricao, boolean concluida) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO,     titulo);
        values.put(COLUMN_DISCIPLINA, disciplina);
        values.put(COLUMN_DATA,       data);
        values.put(COLUMN_PRIORIDADE, prioridade);
        values.put(COLUMN_DESCRICAO,  descricao);
        values.put(COLUMN_CONCLUIDA,  concluida ? 1 : 0);
        return db.insert(TABLE_NAME, null, values);
    }

    public int atualizarTarefa(int id, String titulo, String disciplina, String data,
                               String prioridade, String descricao, boolean concluida) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO,     titulo);
        values.put(COLUMN_DISCIPLINA, disciplina);
        values.put(COLUMN_DATA,       data);
        values.put(COLUMN_PRIORIDADE, prioridade);
        values.put(COLUMN_DESCRICAO,  descricao);
        values.put(COLUMN_CONCLUIDA,  concluida ? 1 : 0);
        return db.update(TABLE_NAME, values,
                COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int excluirTarefa(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME,
                COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    public Cursor buscarTarefas(String prioridade, boolean soConcluidas, String ordem) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME;
        ArrayList<String> condicoes = new ArrayList<>();

        if (prioridade != null && !prioridade.equals("Todas")) {
            condicoes.add(COLUMN_PRIORIDADE + " = '" + prioridade + "'");
        }
        if (soConcluidas) {
            condicoes.add(COLUMN_CONCLUIDA + " = 1");
        }
        if (!condicoes.isEmpty()) {
            query += " WHERE " + condicoes.get(0);
            for (int i = 1; i < condicoes.size(); i++) {
                query += " AND " + condicoes.get(i);
            }
        }
        if (ordem.equals("Data")) {
            query += " ORDER BY " + COLUMN_DATA + " ASC";
        } else if (ordem.equals("Prioridade")) {
            query += " ORDER BY CASE " + COLUMN_PRIORIDADE
                   + " WHEN 'Alta' THEN 1"
                   + " WHEN 'Média' THEN 2"
                   + " WHEN 'Baixa' THEN 3"
                   + " ELSE 4 END ASC";
        }

        return db.rawQuery(query, null);
    }

    public Cursor buscarPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME
                + " WHERE " + COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }
}

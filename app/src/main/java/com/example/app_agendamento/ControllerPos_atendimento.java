package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class ControllerPos_atendimento {
    BancoDados banco;

    public ControllerPos_atendimento(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public boolean registrarResultado(int idAtendimento, String assunto, String observacoes) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String PESQUISA_POS = "SELECT id_pos_atendimento FROM pos_atendimento WHERE id_atendimento = ?";

        Cursor cursor = db.rawQuery(PESQUISA_POS, new String[]{String.valueOf(idAtendimento)});
        if (cursor.moveToFirst()) {
            String ATUALIZA_POS = "UPDATE pos_atendimento SET assunto_tratado = ?" + ", observacoes = ?" + " WHERE id_atendimento = ?";
            db.execSQL(ATUALIZA_POS, new Object[]{assunto, observacoes, idAtendimento});
        } else {
            String INSERE_POS = "INSERT INTO pos_atendimento " +
                    "(id_atendimento, assunto_tratado, observacoes) VALUES (?, ?, ?)";

            db.execSQL(INSERE_POS, new Object[]{idAtendimento, assunto, observacoes});
        }
        cursor.close();
        db.close();

        return true;
    }

    public void cancelar(int idAtendimento, String motivo) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String PESQUISA_POS = "SELECT id_pos_atendimento FROM pos_atendimento WHERE id_atendimento = ?";

        Cursor cursor = db.rawQuery(PESQUISA_POS, new String[]{String.valueOf(idAtendimento)});
        if (cursor.moveToFirst()) {
            String ATUALIZA_MOTIVO = "UPDATE pos_atendimento SET motivo_cancelamento = ?"
                    + " WHERE id_atendimento = ?";

            db.execSQL(ATUALIZA_MOTIVO, new Object[]{motivo, idAtendimento});
        } else {
            String INSERE_MOTIVO = "INSERT INTO pos_atendimento (id_atendimento, motivo_cancelamento) VALUES (?, ?)";
            db.execSQL(INSERE_MOTIVO, new Object[]{idAtendimento, motivo});
        }
        cursor.close();
        String ATUALIZA_SITUACAO = "UPDATE atendimento SET situacao = ? WHERE id_atendimento = ?";
        db.execSQL(ATUALIZA_SITUACAO, new Object[]{"Cancelado", idAtendimento});

        db.close();
    }

    public Cursor buscarPosAtendimento(int idAtendimento) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_POS = "SELECT * FROM pos_atendimento WHERE id_atendimento = ?";

        Cursor cursor = db.rawQuery(CONSULTA_POS, new String[]{String.valueOf(idAtendimento)});
        return cursor;
    }
}

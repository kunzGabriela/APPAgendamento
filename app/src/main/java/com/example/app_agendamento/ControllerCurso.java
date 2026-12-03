package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class ControllerCurso {
    BancoDados banco;

    public ControllerCurso(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public Cursor consultarCursos() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_CURSOS = "SELECT id_curso, nome FROM curso ORDER BY nome";
        Cursor cursor = db.rawQuery(CONSULTA_CURSOS, null);

        return cursor;
    }
}

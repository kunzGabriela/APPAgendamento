package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class ControllerAtendimento_aluno {
    BancoDados banco;

    public ControllerAtendimento_aluno(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public void cadastra(int idAtendimento, int idAluno) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String INSERE_ATENDIMENTO_ALUNO = "INSERT INTO atendimento_aluno " +
                "(id_atendimento, id_aluno, presenca) VALUES (?, ?, ?)";

        db.execSQL(INSERE_ATENDIMENTO_ALUNO, new Object[]{idAtendimento, idAluno, "Pendente"});
        db.close();
    }

    public boolean atualizarPresenca(int idAtendimento, String presenca) {
        SQLiteDatabase db = banco.getWritableDatabase();

        String ATUALIZA_PRESENCA = "UPDATE atendimento_aluno SET presenca = ? " + "WHERE id_atendimento = ?";

        try {
            db.execSQL(ATUALIZA_PRESENCA, new Object[]{presenca, idAtendimento});

            Cursor cursor = db.rawQuery("SELECT presenca FROM atendimento_aluno WHERE id_atendimento = ?", new String[]{String.valueOf(idAtendimento)});

            boolean atualizado = false;
            if (cursor.moveToFirst()) {
                String valorSalvo = cursor.getString(0);
                atualizado = presenca.equals(valorSalvo);
            }
            cursor.close();
            db.close();

            return atualizado;

        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public Cursor consultarAlunoAtendimento(int idAtendimento) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ALUNO = "SELECT aluno.*, atendimento_aluno.presenca " +
                "FROM aluno " + "INNER JOIN atendimento_aluno ON aluno.id_aluno = atendimento_aluno.id_aluno " +
                "WHERE atendimento_aluno.id_atendimento = ?";

        Cursor cursor = db.rawQuery(CONSULTA_ALUNO, new String[]{String.valueOf(idAtendimento)});
        return cursor;
    }

    public Cursor consultarPresenca(int idAtendimento) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PRESENCA = "SELECT presenca FROM atendimento_aluno " + "WHERE id_atendimento = ?";

        Cursor cursor = db.rawQuery(CONSULTA_PRESENCA, new String[]{String.valueOf(idAtendimento)});
        return cursor;
    }
}

package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class ControllerProfessor {
    BancoDados banco;

    public ControllerProfessor(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public boolean cadastrar(String nome, String siape, String email, String senha) {
        SQLiteDatabase db = banco.getWritableDatabase();

        try {
            String PESQUISA_PROFESSOR = "SELECT id_professor FROM professor WHERE siape = ?";

            Cursor cursor = db.rawQuery(PESQUISA_PROFESSOR, new String[]{siape});
            if (cursor.moveToFirst()) {
                cursor.close();
                db.close();
                return false;
            }
            cursor.close();
            String INSERE_PROFESSOR = "INSERT INTO professor (nome, siape, email) VALUES (?, ?, ?)";
            db.execSQL(INSERE_PROFESSOR, new Object[]{nome, siape, email});

            String CONSULTA_ID = "SELECT id_professor FROM professor WHERE siape = ?";
            Cursor consulta = db.rawQuery(CONSULTA_ID, new String[]{siape});

            int idProfessor = 0;
            if (consulta.moveToFirst()) {
                idProfessor = consulta.getInt(0);
            }
            consulta.close();

            if (idProfessor == 0) {
                db.close();
                return false;
            }

            String INSERE_USUARIO = "INSERT INTO usuario (login, senha, id_professor) VALUES (?, ?, ?)";
            db.execSQL(INSERE_USUARIO, new Object[]{siape, senha, idProfessor});
            db.close();
            return true;

        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public Cursor buscarProfessor(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PROFESSOR = "SELECT * FROM professor WHERE id_professor = ?";
        Cursor cursor = db.rawQuery(CONSULTA_PROFESSOR, new String[]{String.valueOf(idProfessor)});

        return cursor;
    }

    public Cursor consultarProfessor() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PROFESSORES = "SELECT * FROM professor ORDER BY nome";
        Cursor cursor = db.rawQuery(CONSULTA_PROFESSORES, null);

        return cursor;
    }

    public boolean alterar(int idProfessor, String nome, String siape, String email) {
        SQLiteDatabase db = banco.getWritableDatabase();

        try {
            String PESQUISA_SIAPE = "SELECT id_professor FROM professor " + "WHERE siape = ? AND id_professor != ?";
            Cursor cursor = db.rawQuery(PESQUISA_SIAPE, new String[]{siape, String.valueOf(idProfessor)});

            if (cursor.moveToFirst()) {
                cursor.close();
                db.close();
                return false;
            }
            cursor.close();

            String ATUALIZA_PROFESSOR = "UPDATE professor SET nome = ?, siape = ?, email = ? " + "WHERE id_professor = ?";
            db.execSQL(ATUALIZA_PROFESSOR, new Object[]{nome, siape, email, idProfessor});

            String ATUALIZA_LOGIN = "UPDATE usuario SET login = ? WHERE id_professor = ?";
            db.execSQL(ATUALIZA_LOGIN, new Object[]{siape, idProfessor});

            db.close();
            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public boolean excluir(int idProfessor) {
        SQLiteDatabase db = banco.getWritableDatabase();

        try {
            String APAGA_USUARIO = "DELETE FROM usuario WHERE id_professor = ?";
            db.execSQL(APAGA_USUARIO, new Object[]{idProfessor});

            String APAGA_PROFESSOR = "DELETE FROM professor WHERE id_professor = ?";
            db.execSQL(APAGA_PROFESSOR, new Object[]{idProfessor});

            db.close();
            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public String buscarNomeProfessor(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT nome FROM professor WHERE id_professor = ?", new String[]{String.valueOf(idProfessor)});

        String nome = "Professora";

        if (cursor.moveToFirst()) {
            nome = cursor.getString(0);
        }
        cursor.close();
        db.close();

        return nome;
    }
}


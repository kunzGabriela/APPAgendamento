package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class ControllerAluno {
    BancoDados banco;

    public ControllerAluno(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public boolean cadastrar(String nome, String matricula, String email, String dataNascimento, int idCurso) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String PESQUISA_ALUNO = "SELECT id_aluno FROM aluno WHERE matricula = ?";

        Cursor cursor = db.rawQuery(PESQUISA_ALUNO, new String[]{matricula});
        if (cursor.moveToFirst()) {
            cursor.close();
            return false;
        }
        cursor.close();
        String INSERE_ALUNO = "INSERT INTO aluno " + "(nome, matricula, email, dataNascimento, id_curso) " + "VALUES (?, ?, ?, ?, ?)";

        try {
            db.execSQL(INSERE_ALUNO, new Object[]{nome, matricula, email, dataNascimento, idCurso});
            db.close();

            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public Cursor buscarAluno(int idAluno) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ALUNO = "SELECT * FROM aluno WHERE id_aluno = ?";
        Cursor cursor = db.rawQuery(CONSULTA_ALUNO, new String[]{String.valueOf(idAluno)});

        return cursor;
    }

    public Cursor consultarAlunos() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ALUNOS = "SELECT aluno.*, curso.nome AS nome_curso " +
                "FROM aluno " + "INNER JOIN curso ON aluno.id_curso = curso.id_curso " + "ORDER BY aluno.nome";

        Cursor cursor = db.rawQuery(CONSULTA_ALUNOS, null);

        return cursor;
    }

    public boolean alterar(int idAluno, String nome, String matricula, String email, String dataNascimento, String idCurso) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String ATUALIZA_ALUNO = "UPDATE aluno SET nome = ?, matricula = ?, " +
                "email = ?, dataNascimento = ?, id_curso = ? " + "WHERE id_aluno = ?";

        try {
            db.execSQL(ATUALIZA_ALUNO, new Object[]{nome, matricula, email, dataNascimento, Integer.parseInt(idCurso), idAluno});
            db.close();

            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public boolean excluir(int idAluno) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String APAGA_ALUNO = "DELETE FROM aluno WHERE id_aluno = ?";

        try {
            db.execSQL(APAGA_ALUNO, new Object[]{idAluno});
            db.close();

            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public boolean verificarMatricula(String matricula) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String PESQUISA_MATRICULA = "SELECT id_aluno FROM aluno WHERE matricula = ?";

        Cursor cursor = db.rawQuery(PESQUISA_MATRICULA, new String[]{matricula});
        boolean existe = cursor.moveToFirst();

        cursor.close();
        db.close();
        return existe;
    }

    public boolean editar(int idAluno, String nome, String matricula, String email, String dataNascimento, int idCurso) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String EDITAR_ALUNO = "UPDATE aluno SET nome = ?, matricula = ?, " + "email = ?, dataNascimento = ?, id_curso = ? " + "WHERE id_aluno = ?";

        try {
            db.execSQL(EDITAR_ALUNO, new Object[]{nome, matricula, email, dataNascimento, idCurso, idAluno});

            db.close();
            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }
}

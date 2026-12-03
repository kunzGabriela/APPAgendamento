package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class ControllerUsuario {
    private BancoDados banco;

    public ControllerUsuario(Context contexto) {
        this.banco = new BancoDados(contexto);
    }

    public boolean cadastrarUsuario(String login, String senha, int idProfessor) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String INSERE_USUARIO = "INSERT INTO usuario (login, senha, id_professor) VALUES (?, ?, ?)";

        try {
            db.execSQL(INSERE_USUARIO, new Object[]{login, senha, idProfessor});

            db.close();
            return true;
        } catch (Exception ex) {
            db.close();
            return false;
        }
    }

    public int validarLogin(String login, String senha) {
        int idProfessor = -1;

        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_USUARIO = "SELECT id_professor FROM usuario WHERE login = ? AND senha = ?";

        try {
            Cursor cursor = db.rawQuery(CONSULTA_USUARIO, new String[]{login, senha});
            if (cursor.moveToFirst()) {
                idProfessor = cursor.getInt(0);
            }
            cursor.close();
            db.close();
        } catch (Exception ex) {
            db.close();
            return -1;
        }
        return idProfessor;
    }

    public boolean verificarLogin(String login) {
        boolean existe = false;

        SQLiteDatabase db = banco.getReadableDatabase();
        String PESQUISA_LOGIN = "SELECT id_usuario FROM usuario WHERE login = ?";

        try {
            Cursor cursor = db.rawQuery(PESQUISA_LOGIN, new String[]{login});
            if (cursor.moveToFirst()) {
                existe = true;
            }
            cursor.close();
            db.close();
        } catch (Exception ex) {
            db.close();
            return false;
        }
        return existe;
    }

    public String buscarLogin(int idUsuario) {
        String login = "";

        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_USUARIO = "SELECT login FROM usuario WHERE id_usuario = ?";

        try {
            Cursor cursor = db.rawQuery(CONSULTA_USUARIO, new String[]{String.valueOf(idUsuario)});
            if (cursor.moveToFirst()) {
                login = cursor.getString(0);
            }

            cursor.close();
            db.close();
        } catch (Exception ex) {
            db.close();
            return "";
        }
        return login;
    }

    public boolean alterarLogin(int idUsuario, String novoLogin) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String ATUALIZA_USUARIO = "UPDATE usuario SET login = ? WHERE id_usuario = ?";

        try {
            db.execSQL(ATUALIZA_USUARIO, new Object[]{novoLogin, idUsuario});

            db.close();
            return true;
        } catch (Exception ex) {
            db.close();
            return false;
        }
    }

    public boolean alterarSenha(int idProfessor, String novaSenha) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String ATUALIZA_SENHA = "UPDATE usuario SET senha = ? WHERE id_professor = ?";

        try {
            db.execSQL(ATUALIZA_SENHA, new Object[]{novaSenha, idProfessor});

            db.close();
            return true;
        } catch (Exception ex) {
            db.close();
            return false;
        }
    }

    public boolean excluirUsuario(int idUsuario) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String APAGA_USUARIO = "DELETE FROM usuario WHERE id_usuario = ?";

        try {
            db.execSQL(APAGA_USUARIO, new Object[]{idUsuario});

            db.close();
            return true;
        } catch (Exception ex) {
            db.close();
            return false;
        }
    }

    public boolean verificarProfessor(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        boolean existe = false;

        try {
            String sql = "SELECT id_usuario FROM usuario WHERE id_professor = ?";
            Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(idProfessor)});

            if (cursor.moveToFirst()) {
                existe = true;
            }
            cursor.close();
            db.close();
        } catch (Exception ex) {
            db.close();
            return false;
        }
        return existe;
    }
}



package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ControllerPendencia {
    BancoDados banco;

    public ControllerPendencia(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public String dataAtual() {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return formato.format(new Date());
    }

    public String horarioAtual() {
        SimpleDateFormat formato = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return formato.format(new Date());
    }

    public void cadastrar(int idAtendimento, String descricao, String dataLimite) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String INSERE_PENDENCIA = "INSERT INTO pendencia " +
                "(id_atendimento, descricao, data_limite, situacao) " + "VALUES (?, ?, ?, ?)";

        db.execSQL(INSERE_PENDENCIA, new Object[]{idAtendimento, descricao, dataLimite, "Pendente"});
        db.close();
    }

    public void atualizarSituacao(int idPendencia, String situacao) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String ATUALIZA_SITUACAO = "UPDATE pendencia SET situacao = ? "
                + " WHERE id_pendencia = ? ";

        db.execSQL(ATUALIZA_SITUACAO, new Object[]{situacao, idPendencia});
        db.close();
    }

    public Cursor consultar() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PENDENCIAS = "SELECT * FROM pendencia ORDER BY data_limite";

        Cursor cursor = db.rawQuery(CONSULTA_PENDENCIAS, null);
        return cursor;
    }

    public Cursor consultarPendentes() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PENDENTES = "SELECT * FROM pendencia " + "WHERE situacao = ? ORDER BY data_limite";

        Cursor cursor = db.rawQuery(CONSULTA_PENDENTES, new String[]{"Pendente"});
        return cursor;
    }

    public Cursor consultarAtrasos() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ATRASOS = "SELECT * FROM pendencia " +
                "WHERE situacao = ? AND data_limite < ? " + "ORDER BY data_limite";

        Cursor cursor = db.rawQuery(CONSULTA_ATRASOS, new String[]{"Pendente", dataAtual()});
        return cursor;
    }

    public Cursor buscarPendencia(int idPendencia, int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String BUSCAR_PENDENCIA = "SELECT pendencia.*, " + "aluno.nome AS nome_aluno " +
                "FROM pendencia " +
                "INNER JOIN atendimento ON pendencia.id_atendimento = atendimento.id_atendimento " +
                "INNER JOIN atendimento_aluno ON atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE pendencia.id_pendencia = ? " + "AND atendimento.id_professor = ?";

        Cursor cursor = db.rawQuery(BUSCAR_PENDENCIA, new String[]{String.valueOf(idPendencia), String.valueOf(idProfessor)});
        return cursor;
    }

    public void excluir(int idPendencia) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String EXCLUIR_PENDENCIA = "DELETE FROM pendencia " + "WHERE id_pendencia = ?";

        db.execSQL(EXCLUIR_PENDENCIA, new Object[]{idPendencia});
        db.close();
    }

    public Cursor consultarAtrasosProfessor(int idProfessor){
        SQLiteDatabase db = banco.getReadableDatabase();
        String dataAtual = dataAtual();
        String CONSULTA = "SELECT pendencia.id_pendencia, " +
                "pendencia.id_atendimento, " + "pendencia.descricao, " +
                "pendencia.data_limite, " + "pendencia.situacao, " +
                "aluno.nome AS nome_aluno " + "FROM pendencia " +
                "INNER JOIN atendimento ON pendencia.id_atendimento = atendimento.id_atendimento " +
                "INNER JOIN atendimento_aluno ON atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE pendencia.situacao = ? " + "AND pendencia.data_limite < ? " +
                "AND atendimento.id_professor = ? " + "ORDER BY pendencia.data_limite";


        Cursor cursor = db.rawQuery(CONSULTA, new String[]{"Pendente", dataAtual, String.valueOf(idProfessor)});
        return cursor;
    }
}

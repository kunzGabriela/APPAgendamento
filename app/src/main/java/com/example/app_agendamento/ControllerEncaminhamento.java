package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class ControllerEncaminhamento {
    BancoDados banco;

    public ControllerEncaminhamento(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public void cadastrar(int idAluno, int idAtendimento, String descricao, String data) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String INSERE_ENCAMINHAMENTO = "INSERT INTO encaminhamento " +
                "(id_aluno, id_atendimento, descricao, data, situacao) " + "VALUES (?, ?, ?, ?, ?)";

        db.execSQL(INSERE_ENCAMINHAMENTO, new Object[]{idAluno, idAtendimento, descricao, data, "Pendente"});
        db.close();
    }

    public void atualizarSituacao(int idEncaminhamento, String situacao) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String ATUALIZA_SITUACAO = "UPDATE encaminhamento SET situacao = ?"
                + " WHERE id_encaminhamento = ?";

        db.execSQL(ATUALIZA_SITUACAO, new Object[]{situacao, idEncaminhamento});
        db.close();
    }

    public Cursor consultar() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ENCAMINHAMENTOS = "SELECT encaminhamento.*, " +
                "aluno.nome AS nome_aluno " + "FROM encaminhamento " +
                "INNER JOIN aluno ON encaminhamento.id_aluno = aluno.id_aluno " +
                "ORDER BY encaminhamento.data";

        Cursor cursor = db.rawQuery(CONSULTA_ENCAMINHAMENTOS, null);
        return cursor;
    }

    public Cursor ConsultarPendentes() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PENDENTES = "SELECT encaminhamento.*, " +
                "aluno.nome AS nome_aluno " +
                "FROM encaminhamento " + "INNER JOIN aluno ON encaminhamento.id_aluno = aluno.id_aluno " +
                "WHERE encaminhamento.situacao = ? " + "ORDER BY encaminhamento.data";

        Cursor cursor = db.rawQuery(CONSULTA_PENDENTES, new String[]{"Pendente"});
        return cursor;
    }

    public Cursor buscarEncaminhamento(int idEncaminhamento, int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String BUSCAR_ENCAMINHAMENTO = "SELECT encaminhamento.*, " + "aluno.nome AS nome_aluno " +
                "FROM encaminhamento " + "INNER JOIN aluno ON encaminhamento.id_aluno = aluno.id_aluno " +
                "INNER JOIN atendimento ON encaminhamento.id_atendimento = atendimento.id_atendimento " +
                "WHERE encaminhamento.id_encaminhamento = ? " + "AND atendimento.id_professor = ?";

        Cursor cursor = db.rawQuery(BUSCAR_ENCAMINHAMENTO, new String[]{String.valueOf(idEncaminhamento), String.valueOf(idProfessor)});
        return cursor;
    }

    public void excluir(int idEncaminhamento) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String EXCLUIR_ENCAMINHAMENTO = "DELETE FROM encaminhamento " + "WHERE id_encaminhamento = ?";

        db.execSQL(EXCLUIR_ENCAMINHAMENTO, new Object[]{idEncaminhamento});
        db.close();
    }

    public Cursor consultarPendenciasProfessor(int idProfessor){
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA = "SELECT encaminhamento.id_encaminhamento, " +
                "encaminhamento.id_atendimento, encaminhamento.descricao, " +
                "encaminhamento.data, encaminhamento.situacao, " +
                "aluno.nome AS nome_aluno " + "FROM encaminhamento " +
                "INNER JOIN aluno ON encaminhamento.id_aluno = aluno.id_aluno " +
                "INNER JOIN atendimento ON " + "encaminhamento.id_atendimento = atendimento.id_atendimento " +
                "WHERE encaminhamento.situacao = ? " + "AND atendimento.id_professor = ? " +
                "ORDER BY encaminhamento.data";

        Cursor cursor = db.rawQuery(CONSULTA, new String[]{"Pendente",String.valueOf(idProfessor) });
        return cursor;
    }
}

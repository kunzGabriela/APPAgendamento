package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ControllerDashboard {
    BancoDados banco;

    public ControllerDashboard(Context contexto) {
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

    public int atendimentosHoje(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_HOJE = "SELECT COUNT(*) FROM atendimento " +
                "WHERE id_professor = ? AND data = ? AND situacao = 'Agendado'";

        Cursor cursor = db.rawQuery(CONSULTA_HOJE, new String[]{String.valueOf(idProfessor), dataAtual()});

        int quantidade = 0;
        if (cursor.moveToFirst()) {
            quantidade = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return quantidade;
    }

    public Cursor atendimentoDoDia(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_DIA = "SELECT atendimento.*, aluno.nome AS nome_aluno " +
                "FROM atendimento " + "INNER JOIN atendimento_aluno ON atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE atendimento.id_professor = ? AND atendimento.data = ? " +
                "ORDER BY atendimento.horario";

        Cursor cursor = db.rawQuery(CONSULTA_DIA, new String[]{String.valueOf(idProfessor), dataAtual()});
        return cursor;
    }

    public Cursor proximosAtendimentos(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PROXIMOS = "SELECT COUNT(*) FROM atendimento " +
                "WHERE id_professor = ? AND situacao = 'Agendado' " +
                "AND (data > ? OR (data = ? AND horario >= ?))";

        Cursor cursor = db.rawQuery(CONSULTA_PROXIMOS, new String[]{String.valueOf(idProfessor), dataAtual(), dataAtual(), horarioAtual()});
        return cursor;
    }

    public int atendimentosRealizados(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_REALIZADAS = "SELECT COUNT(*) FROM atendimento " +
                "WHERE id_professor = ? " + "AND situacao IN ('Realizado conforme o previsto', 'Realizado parcialmente')";

        Cursor cursor = db.rawQuery(CONSULTA_REALIZADAS, new String[]{String.valueOf(idProfessor)});
        int quantidade = 0;
        if (cursor.moveToFirst()) {
            quantidade = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return quantidade;
    }

    public int atendimentosCancelados(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_CANCELADAS = "SELECT COUNT(*) FROM atendimento " + "WHERE id_professor = ? AND situacao = 'Cancelado'";

        Cursor cursor = db.rawQuery(CONSULTA_CANCELADAS, new String[]{String.valueOf(idProfessor)});
        int quantidade = 0;
        if (cursor.moveToFirst()) {
            quantidade = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return quantidade;
    }

    public int encaminhamentosPendentes(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ENCAMINHAMENTOS = "SELECT COUNT(*) FROM encaminhamento " +
                "INNER JOIN atendimento ON encaminhamento.id_atendimento = atendimento.id_atendimento " +
                "WHERE atendimento.id_professor = ? AND encaminhamento.situacao = 'Pendente'";

        Cursor cursor = db.rawQuery(CONSULTA_ENCAMINHAMENTOS, new String[]{String.valueOf(idProfessor)});
        int quantidade = 0;
        if (cursor.moveToFirst()) {
            quantidade = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return quantidade;
    }

    public int pendenciasAtrasadas(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ATRASADAS = "SELECT COUNT(*) FROM pendencia " +
                "INNER JOIN atendimento ON pendencia.id_atendimento = atendimento.id_atendimento " +
                "WHERE atendimento.id_professor = ? " +
                "AND pendencia.situacao = 'Pendente' AND pendencia.data_limite < ?";

        Cursor cursor = db.rawQuery(CONSULTA_ATRASADAS, new String[]{String.valueOf(idProfessor), dataAtual()});
        int quantidade = 0;
        if (cursor.moveToFirst()) {
            quantidade = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return quantidade;
    }

    public int estudantesAcompanhados(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ESTUDANTES = "SELECT COUNT(DISTINCT atendimento_aluno.id_aluno) " +
                "FROM atendimento_aluno " + "INNER JOIN atendimento ON atendimento_aluno.id_atendimento = atendimento.id_atendimento " +
                "WHERE atendimento.id_professor = ?";

        Cursor cursor = db.rawQuery(CONSULTA_ESTUDANTES, new String[]{String.valueOf(idProfessor)});
        int quantidade = 0;
        if (cursor.moveToFirst()) {
            quantidade = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return quantidade;
    }

    public Cursor consultarProximosAtendimentos(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_PROXIMOS = "SELECT " + "atendimento.id_atendimento, " + "atendimento.data, " +
                "atendimento.horario, " + "atendimento.duracao, " + "atendimento.disciplina, " +
                "atendimento.modalidade, " + "aluno.nome AS nome_aluno " +
                "FROM atendimento " + "INNER JOIN atendimento_aluno ON " +
                "atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON " + "atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE atendimento.id_professor = ? " + "AND atendimento.situacao = 'Agendado' " +
                "AND (atendimento.data > ? OR " + "(atendimento.data = ? AND atendimento.horario >= ?)) " +
                "ORDER BY atendimento.data, atendimento.horario " + "LIMIT 2";

        Cursor cursor = db.rawQuery(CONSULTA_PROXIMOS, new String[]{String.valueOf(idProfessor), dataAtual(), dataAtual(), horarioAtual()});
        return cursor;
    }

    public Cursor consultarEstudantesAcompanhados(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA = "SELECT aluno.id_aluno, aluno.nome, aluno.matricula, " +
                "COUNT(DISTINCT atendimento.id_atendimento) AS total_atendimentos, " +
                "(SELECT MAX(atendimento2.id_atendimento) " +
                "FROM atendimento atendimento2 " + "INNER JOIN atendimento_aluno aa2 ON " +
                "atendimento2.id_atendimento = aa2.id_atendimento " +
                "WHERE aa2.id_aluno = aluno.id_aluno " + "AND atendimento2.id_professor = ?) AS id_atendimento " +
                "FROM aluno " + "INNER JOIN atendimento_aluno ON " +
                "aluno.id_aluno = atendimento_aluno.id_aluno " + "INNER JOIN atendimento ON " +
                "atendimento_aluno.id_atendimento = atendimento.id_atendimento " +
                "WHERE atendimento.id_professor = ? " + "GROUP BY aluno.id_aluno, aluno.nome, aluno.matricula " +
                "ORDER BY aluno.nome";

        Cursor cursor = db.rawQuery(CONSULTA, new String[]{String.valueOf(idProfessor), String.valueOf(idProfessor)});
        return cursor;
    }
}

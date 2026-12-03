package com.example.app_agendamento;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;


public class ControllerAtendimento {
    BancoDados banco;

    public ControllerAtendimento(Context contexto) {
        banco = new BancoDados(contexto);
    }

    public int cadastrar(int idProfessor, int idAluno, String data, String horario, String duracao, String disciplina, String tipo, String modalidade, String localLink, String descricao, String observacoes) {
        SQLiteDatabase db = banco.getWritableDatabase();


        try {
            String INSERE_ATENDIMENTO = "INSERT INTO atendimento " + "(id_professor, data, horario, duracao, disciplina, tipo, modalidade, local_link, descricao, observacoes, situacao) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            db.execSQL(INSERE_ATENDIMENTO, new Object[]{idProfessor, data, horario, duracao, disciplina, tipo, modalidade, localLink, descricao, observacoes, "Agendado"});

            String CONSULTA_ID = "SELECT MAX(id_atendimento) FROM atendimento";
            Cursor cursor = db.rawQuery(CONSULTA_ID, null);

            int idAtendimento = -1;
            if (cursor.moveToFirst()) {
                idAtendimento = cursor.getInt(0);
            }

            cursor.close();
            if (idAtendimento == -1) {
                db.close();
                return -1;
            }

            String INSERE_ALUNO = "INSERT INTO atendimento_aluno " + "(id_atendimento, id_aluno, presenca) VALUES (?, ?, ?)";
            db.execSQL(INSERE_ALUNO, new Object[]{idAtendimento, idAluno, "Pendente"});

            db.close();
            return idAtendimento;
        } catch (Exception e) {
            db.close();
            return -1;
        }
    }

    public Cursor buscarAtendimento(int idAtendimento, int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String SQL =  "SELECT atendimento.*, " + "aluno.id_aluno AS id_aluno, " +
                "aluno.nome AS nome_aluno, " + "aluno.matricula AS matricula, " +
                "atendimento_aluno.presenca AS presenca " +
                "FROM atendimento " + "INNER JOIN atendimento_aluno ON atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE atendimento.id_atendimento = ? " + "AND atendimento.id_professor = ?";

        Cursor cursor = db.rawQuery(SQL, new String[]{String.valueOf(idAtendimento), String.valueOf(idProfessor)});
        return cursor;
    }

    public Cursor consultarAtendimentos(int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ATENDIMENTOS = "SELECT atendimento.*, aluno.id_aluno, " + "aluno.nome AS nome_aluno " +
                "FROM atendimento " + "INNER JOIN atendimento_aluno ON " + "atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON " + "atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE atendimento.id_professor = ? " + "ORDER BY atendimento.data, atendimento.horario";

        Cursor cursor = db.rawQuery(CONSULTA_ATENDIMENTOS, new String[]{String.valueOf(idProfessor)});
        return cursor;
    }

    public Cursor consultarTodosAtendimentos() {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA_ATENDIMENTOS = "SELECT atendimento.*, aluno.id_aluno, " + "aluno.nome AS nome_aluno " +
                "FROM atendimento " + "INNER JOIN atendimento_aluno ON " +
                "atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON " + "atendimento_aluno.id_aluno = aluno.id_aluno " +
                "ORDER BY atendimento.data, atendimento.horario";

        Cursor cursor = db.rawQuery(CONSULTA_ATENDIMENTOS, null);
        return cursor;
    }

    public boolean alterar(int idAtendimento, int idProfessor, int idAluno, String data, String horario, String duracao, String disciplina,
                           String tipo, String modalidade, String localLink, String descricao, String observacoes) {

        SQLiteDatabase db = banco.getWritableDatabase();

        String VERIFICA = "SELECT id_atendimento FROM atendimento " + "WHERE id_atendimento = ? AND id_professor = ? AND situacao = ?";

        Cursor cursor = db.rawQuery(VERIFICA, new String[]{String.valueOf(idAtendimento), String.valueOf(idProfessor), "Agendado"});

        boolean permitido = cursor.moveToFirst();
        cursor.close();
        if (!permitido) {
            db.close();
            return false;
        }
        try {
            String ATUALIZA_ATENDIMENTO = "UPDATE atendimento SET data = ?, horario = ?, " +
                    "duracao = ?, disciplina = ?, tipo = ?, modalidade = ?, " +
                    "local_link = ?, descricao = ?, observacoes = ? " +
                    "WHERE id_atendimento = ? AND id_professor = ? AND situacao = ?";

            db.execSQL(ATUALIZA_ATENDIMENTO, new Object[]{data, horario, duracao, disciplina, tipo, modalidade, localLink, descricao, observacoes, idAtendimento, idProfessor, "Agendado"});

            String ATUALIZA_ALUNO = "UPDATE atendimento_aluno SET id_aluno = ? " + "WHERE id_atendimento = ?";
            db.execSQL(ATUALIZA_ALUNO, new Object[]{idAluno, idAtendimento});

            db.close();
            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }


    public boolean atualizarSituacao(int idAtendimento, String situacao) {
        SQLiteDatabase db = banco.getWritableDatabase();
        String ATUALIZA_SITUACAO = "UPDATE atendimento SET situacao = ? " + "WHERE id_atendimento = ?";

        try {
            db.execSQL(ATUALIZA_SITUACAO, new Object[]{situacao, idAtendimento});
            Cursor cursor = db.rawQuery( "SELECT id_atendimento FROM atendimento WHERE id_atendimento = ? AND situacao = ?",
                    new String[]{String.valueOf(idAtendimento), situacao}
            );

            boolean atualizado = cursor.moveToFirst();

            cursor.close();
            db.close();

            return atualizado;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public boolean cancelar(int idAtendimento, int idProfessor, String motivo) {
        if (idAtendimento <= 0 || idProfessor <= 0 || motivo == null || motivo.trim().isEmpty()) {
            return false;
        }
        SQLiteDatabase db = banco.getWritableDatabase();

        String CONSULTA = "SELECT id_atendimento FROM atendimento " + "WHERE id_atendimento = ? AND id_professor = ? AND situacao = ?";
        Cursor cursor = db.rawQuery(CONSULTA, new String[]{String.valueOf(idAtendimento), String.valueOf(idProfessor), "Agendado"});

        boolean permitido = cursor.moveToFirst();
        cursor.close();

        if (!permitido) {
            db.close();
            return false;
        }

        try {
            String CONSULTA_MOTIVO = "SELECT id_atendimento FROM pos_atendimento " + "WHERE id_atendimento = ?";
            Cursor cursorMotivo = db.rawQuery(CONSULTA_MOTIVO, new String[]{String.valueOf(idAtendimento)});

            boolean existeMotivo = cursorMotivo.moveToFirst();
            cursorMotivo.close();

            if (existeMotivo) {
                String ATUALIZA_MOTIVO = "UPDATE pos_atendimento " + "SET motivo_cancelamento = ? WHERE id_atendimento = ?";
                db.execSQL(ATUALIZA_MOTIVO, new Object[]{motivo.trim(), idAtendimento});
            } else {
                String INSERE_MOTIVO = "INSERT INTO pos_atendimento " + "(id_atendimento, motivo_cancelamento) VALUES (?, ?)";
                db.execSQL(INSERE_MOTIVO, new Object[]{idAtendimento, motivo.trim()});
            }
            String ATUALIZA_SITUACAO = "UPDATE atendimento " + "SET situacao = ? " + "WHERE id_atendimento = ? AND id_professor = ? AND situacao = ?";
            db.execSQL(ATUALIZA_SITUACAO, new Object[]{"Cancelado", idAtendimento, idProfessor, "Agendado"});

            db.close();
            return true;
        } catch (Exception e) {
            db.close();
            return false;
        }
    }

    public Cursor consultarPorSituacao(String situacao, int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();

        String CONSULTA_SITUACAO = "SELECT atendimento.*, aluno.nome AS nome_aluno " +
                "FROM atendimento " + "INNER JOIN atendimento_aluno ON " +
                "atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON " + "atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE atendimento.situacao = ? " + "AND atendimento.id_professor = ? " +
                "ORDER BY atendimento.data, atendimento.horario";

        Cursor cursor = db.rawQuery(CONSULTA_SITUACAO, new String[]{situacao, String.valueOf(idProfessor)});
        return cursor;
    }

    public Cursor consultarTela(int idProfessor, String filtroDashboard, String situacao, String pesquisa) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA = "SELECT atendimento.id_atendimento, atendimento.data, " +
                "atendimento.horario, atendimento.duracao, atendimento.disciplina, " +
                "atendimento.tipo, atendimento.modalidade, atendimento.situacao, " +
                "atendimento.descricao, aluno.nome AS nome_aluno, " +
                "professor.nome AS nome_professor " + "FROM atendimento " +
                "INNER JOIN atendimento_aluno ON atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON atendimento_aluno.id_aluno = aluno.id_aluno " +
                "INNER JOIN professor ON atendimento.id_professor = professor.id_professor " +
                "WHERE atendimento.id_professor = ? ";

        java.util.ArrayList<String> parametros = new java.util.ArrayList<>();
        parametros.add(String.valueOf(idProfessor));

        if (filtroDashboard.equals("hoje")) {
            String hoje = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
            CONSULTA += "AND atendimento.data = ?";
            parametros.add(hoje);

        } else if (filtroDashboard.equals("proximos")) {
            String hoje = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
            String horarioAtual = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(new java.util.Date());

            CONSULTA += "AND (atendimento.data > ? OR (atendimento.data = ? AND atendimento.horario >= ?)) ";

            parametros.add(hoje);
            parametros.add(hoje);
            parametros.add(horarioAtual);

        } else if (filtroDashboard.equals("realizados")) {
            CONSULTA += "AND atendimento.situacao IN (?, ?) ";
            parametros.add("Realizado conforme o previsto");
            parametros.add("Realizado parcialmente");

        } else if (filtroDashboard.equals("cancelados")) {
            CONSULTA += "AND atendimento.situacao = ? ";
            parametros.add("Cancelado");
        }

        if (situacao != null && !situacao.equals("Todas")) {
            CONSULTA += "AND atendimento.situacao = ? ";
            parametros.add(situacao);

        } else if (filtroDashboard.equals("hoje") || filtroDashboard.equals("proximos")) {
            CONSULTA += "AND atendimento.situacao = ? ";
            parametros.add("Agendado");
        }

        if (pesquisa != null && !pesquisa.trim().isEmpty()) {
            CONSULTA += "AND (aluno.nome LIKE ? OR professor.nome LIKE ? " +
                    "OR atendimento.disciplina LIKE ? OR atendimento.tipo LIKE ? " +
                    "OR atendimento.data LIKE ? OR " +
                    "strftime('%d/%m/%Y', atendimento.data) LIKE ?) ";

            String busca = "%" + pesquisa.trim() + "%";

            parametros.add(busca);
            parametros.add(busca);
            parametros.add(busca);
            parametros.add(busca);
            parametros.add(busca);
            parametros.add(busca);
        }
        CONSULTA += "ORDER BY atendimento.data, atendimento.horario";
        Cursor cursor = db.rawQuery(CONSULTA, parametros.toArray(new String[0]));

        return cursor;
    }

    public Cursor consultarAgendamentosAluno(int idAluno, int idProfessor) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String CONSULTA = "SELECT atendimento.id_atendimento, " +
                "atendimento.data, atendimento.horario, " +
                "atendimento.disciplina, atendimento.tipo, " +
                "atendimento.situacao, aluno.nome AS nome_aluno " +
                "FROM atendimento " + "INNER JOIN atendimento_aluno ON " +
                "atendimento.id_atendimento = atendimento_aluno.id_atendimento " +
                "INNER JOIN aluno ON " + "atendimento_aluno.id_aluno = aluno.id_aluno " +
                "WHERE atendimento_aluno.id_aluno = ? " + "AND atendimento.id_professor = ? " +
                "AND atendimento.situacao = ? " + "ORDER BY atendimento.data, atendimento.horario";

        Cursor cursor = db.rawQuery(CONSULTA, new String[]{String.valueOf(idAluno), String.valueOf(idProfessor), "Agendado"});

        return cursor;
    }

    public String buscarMotivoCancelamento(int idAtendimento) {
        SQLiteDatabase db = banco.getReadableDatabase();
        String SQL = "SELECT motivo_cancelamento FROM pos_atendimento " + "WHERE id_atendimento = ?";
        Cursor cursor = db.rawQuery(SQL, new String[]{String.valueOf(idAtendimento)});

        String motivo = null;
        if (cursor.moveToFirst()) {
            motivo = cursor.getString(cursor.getColumnIndexOrThrow("motivo_cancelamento"));
        }

        cursor.close();
        db.close();
        return motivo;
    }
}


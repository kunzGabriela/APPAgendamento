package com.example.app_agendamento;

public class AtendimentoAluno {
    int id_atendimento_aluno, id_atendimento, id_aluno;
    String presenca;

    public AtendimentoAluno(int id_atendimento, int id_aluno, String presenca) {
        this.id_atendimento = id_atendimento;
        this.id_aluno = id_aluno;
        this.presenca = presenca;
    }

    public int getId_atendimento_aluno() {
        return id_atendimento_aluno;
    }

    public void setId_atendimento_aluno(int id_atendimento_aluno) {
        this.id_atendimento_aluno = id_atendimento_aluno;
    }

    public int getId_atendimento() {

        return id_atendimento;
    }

    public void setId_atendimento(int id_atendimento) {

        this.id_atendimento = id_atendimento;
    }

    public int getId_aluno() {

        return id_aluno;
    }

    public void setId_aluno(int id_aluno) {

        this.id_aluno = id_aluno;
    }

    public String getPresenca() {

        return presenca;
    }

    public void setPresenca(String presenca) {

        this.presenca = presenca;
    }
}

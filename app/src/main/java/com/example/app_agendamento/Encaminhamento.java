package com.example.app_agendamento;

public class Encaminhamento {
    int id_encaminhamento, id_aluno, id_atendimento;
    String descricao, data, situacao;

    public Encaminhamento(int id_aluno, int id_atendimento,
                          String descricao, String data, String situacao) {

        this.id_aluno = id_aluno;
        this.id_atendimento = id_atendimento;
        this.descricao = descricao;
        this.data = data;
        this.situacao = situacao;
    }

    public int getId_encaminhamento() {

        return id_encaminhamento;
    }

    public void setId_encaminhamento(int id_encaminhamento) {
        this.id_encaminhamento = id_encaminhamento;
    }

    public int getId_aluno() {

        return id_aluno;
    }

    public void setId_aluno(int id_aluno) {

        this.id_aluno = id_aluno;
    }

    public int getId_atendimento() {

        return id_atendimento;
    }

    public void setId_atendimento(int id_atendimento) {

        this.id_atendimento = id_atendimento;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {

        this.descricao = descricao;
    }

    public String getData() {

        return data;
    }

    public void setData(String data) {

        this.data = data;
    }

    public String getSituacao() {

        return situacao;
    }

    public void setSituacao(String situacao) {

        this.situacao = situacao;
    }
}


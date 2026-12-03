package com.example.app_agendamento;

public class Pendencia {
    int id_pendencia, id_atendimento;
    String descricao, data_limite, situacao;

    public Pendencia(int id_atendimento, String descricao,
                     String data_limite, String situacao) {

        this.id_atendimento = id_atendimento;
        this.descricao = descricao;
        this.data_limite = data_limite;
        this.situacao = situacao;
    }

    public int getId_pendencia() {
        return id_pendencia;
    }

    public void setId_pendencia(int id_pendencia) {
        this.id_pendencia = id_pendencia;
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

    public String getData_limite() {
        return data_limite;
    }

    public void setData_limite(String data_limite) {
        this.data_limite = data_limite;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }
}

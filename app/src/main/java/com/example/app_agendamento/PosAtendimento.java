package com.example.app_agendamento;

public class PosAtendimento {
    int id_pos_atendimento, id_atendimento;
    String assunto_tratado, observacoes, motivo_cancelamento;

    public PosAtendimento(int id_atendimento, String assunto_tratado,
                          String observacoes, String motivo_cancelamento) {
        this.id_atendimento = id_atendimento;
        this.assunto_tratado = assunto_tratado;
        this.observacoes = observacoes;
        this.motivo_cancelamento = motivo_cancelamento;
    }

    public int getId_pos_atendimento() {
        return id_pos_atendimento;
    }

    public void setId_pos_atendimento(int id_pos_atendimento) {
        this.id_pos_atendimento = id_pos_atendimento;
    }

    public int getId_atendimento() {

        return id_atendimento;
    }

    public void setId_atendimento(int id_atendimento) {

        this.id_atendimento = id_atendimento;
    }

    public String getAssunto_tratado() {

        return assunto_tratado;
    }

    public void setAssunto_tratado(String assunto_tratado) {
        this.assunto_tratado = assunto_tratado;
    }

    public String getObservacoes() {

        return observacoes;
    }

    public void setObservacoes(String observacoes) {

        this.observacoes = observacoes;
    }

    public String getMotivo_cancelamento() {

        return motivo_cancelamento;
    }

    public void setMotivo_cancelamento(String motivo_cancelamento) {
        this.motivo_cancelamento = motivo_cancelamento;
    }
}

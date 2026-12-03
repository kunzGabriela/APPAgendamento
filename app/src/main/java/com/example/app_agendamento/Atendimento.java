package com.example.app_agendamento;

public class Atendimento {
    int id_atendimento, id_professor;
    String data, horario, duracao, disciplina, tipo,
            modalidade, local_link, descricao, observacoes, situacao;

    public Atendimento(int id_professor, String data, String horario,
                       String duracao, String disciplina, String tipo,
                       String modalidade, String local_link, String descricao,
                       String observacoes, String situacao) {

        this.id_professor = id_professor;
        this.data = data;
        this.horario = horario;
        this.duracao = duracao;
        this.disciplina = disciplina;
        this.tipo = tipo;
        this.modalidade = modalidade;
        this.local_link = local_link;
        this.descricao = descricao;
        this.observacoes = observacoes;
        this.situacao = situacao;
    }

    public int getId_atendimento() {

        return id_atendimento;
    }

    public void setId_atendimento(int id_atendimento) {

        this.id_atendimento = id_atendimento;
    }

    public int getId_professor() {

        return id_professor;
    }

    public void setId_professor(int id_professor) {

        this.id_professor = id_professor;
    }

    public String getData() {

        return data;
    }

    public void setData(String data) {

        this.data = data;
    }

    public String getHorario() {

        return horario;
    }

    public void setHorario(String horario) {

        this.horario = horario;
    }

    public String getDuracao() {

        return duracao;
    }

    public void setDuracao(String duracao) {

        this.duracao = duracao;
    }

    public String getDisciplina() {

        return disciplina;
    }

    public void setDisciplina(String disciplina) {

        this.disciplina = disciplina;
    }

    public String getTipo() {

        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getModalidade() {

        return modalidade;
    }

    public void setModalidade(String modalidade) {

        this.modalidade = modalidade;
    }

    public String getLocal_link() {

        return local_link;
    }

    public void setLocal_link(String local_link) {

        this.local_link = local_link;
    }

    public String getDescricao() {

        return descricao;
    }

    public void setDescricao(String descricao) {

        this.descricao = descricao;
    }

    public String getObservacoes() {

        return observacoes;
    }

    public void setObservacoes(String observacoes) {

        this.observacoes = observacoes;
    }

    public String getSituacao() {

        return situacao;
    }

    public void setSituacao(String situacao) {

        this.situacao = situacao;
    }
}


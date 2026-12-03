package com.example.app_agendamento;

public class Curso {
    int id_curso;
    String nome;

    public Curso(String nome) {
        this.nome = nome;
    }

    public int getId_curso() {

        return id_curso;
    }

    public void setId_curso(int id_curso) {

        this.id_curso = id_curso;
    }

    public String getNome() {

        return nome;
    }

    public void setNome(String nome) {

        this.nome = nome;
    }
}


package com.example.app_agendamento;

public class Professor {
    int id_professor;
    String nome, siape, email;

    public Professor(String nome, String siape, String email) {
        this.nome = nome;
        this.siape = siape;
        this.email = email;
    }

    public int getId_professor() {
        return id_professor;
    }

    public void setId_professor(int id_professor) {

        this.id_professor = id_professor;
    }

    public String getNome() {

        return nome;
    }

    public void setNome(String nome) {

        this.nome = nome;
    }

    public String getSiape() {
        return siape;
    }

    public void setSiape(String siape) {

        this.siape = siape;
    }

    public String getEmail() {

        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}


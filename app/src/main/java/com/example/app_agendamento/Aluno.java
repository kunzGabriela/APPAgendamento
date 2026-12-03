package com.example.app_agendamento;

public class Aluno {
    int id_aluno;
    String nome, matricula, email, dataNascimento, curso;

    public Aluno(String nome, String matricula, String email,
                 String dataNascimento, String curso) {
        this.nome = nome;
        this.matricula = matricula;
        this.email = email;
        this.dataNascimento = dataNascimento;
        this.curso = curso;
    }

    public int getId_aluno() {

        return id_aluno;
    }

    public void setId_aluno(int id_aluno) {

        this.id_aluno = id_aluno;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {

        this.nome = nome;
    }

    public String getMatricula() {

        return matricula;
    }

    public void setMatricula(String matricula) {

        this.matricula = matricula;
    }

    public String getEmail() {

        return email;
    }

    public void setEmail(String email) {

        this.email = email;
    }

    public String getDataNascimento() {

        return dataNascimento;
    }

    public void setDataNascimento(String dataNascimento) {

        this.dataNascimento = dataNascimento;
    }

    public String getCurso() {

        return curso;
    }

    public void setCurso(String curso) {

        this.curso = curso;
    }
}

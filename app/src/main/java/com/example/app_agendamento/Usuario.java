package com.example.app_agendamento;

public class Usuario {
    int id_usuario, id_professor;
    String login, senha;

    public Usuario(String login, String senha, int id_professor) {
        this.login = login;
        this.senha = senha;
        this.id_professor = id_professor;
    }

    public int getId_usuario() {
        return id_usuario;
    }

    public void setId_usuario(int id_usuario) {
        this.id_usuario = id_usuario;
    }

    public int getId_professor() {
        return id_professor;
    }

    public void setId_professor(int id_professor) {
        this.id_professor = id_professor;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}


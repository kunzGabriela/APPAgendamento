package com.example.app_agendamento;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BancoDados extends SQLiteOpenHelper {

    String tab_professor = "CREATE TABLE IF NOT EXISTS professor (" +
            "id_professor INTEGER PRIMARY KEY AUTOINCREMENT," + "nome VARCHAR(100)," +
            "siape VARCHAR(20) UNIQUE," + "email VARCHAR(100))";
    String tab_usuario = "CREATE TABLE IF NOT EXISTS usuario (" +
            "id_usuario INTEGER PRIMARY KEY AUTOINCREMENT," +
            "login VARCHAR(50) UNIQUE," + "senha VARCHAR(100)," +
            "id_professor INTEGER," + "FOREIGN KEY (id_professor) REFERENCES professor(id_professor))";
    String tab_curso = "CREATE TABLE IF NOT EXISTS curso (" +
            "id_curso INTEGER PRIMARY KEY AUTOINCREMENT," +
            "nome VARCHAR(100) UNIQUE)";
    String tab_aluno = "CREATE TABLE IF NOT EXISTS aluno (" +
            "id_aluno INTEGER PRIMARY KEY AUTOINCREMENT," +
            "nome VARCHAR(100)," + "matricula VARCHAR(20) UNIQUE," +
            "email VARCHAR(100)," + "dataNascimento VARCHAR(15)," +
            "id_curso INTEGER," + "FOREIGN KEY (id_curso) REFERENCES curso(id_curso))";

    String tab_atendimento = "CREATE TABLE IF NOT EXISTS atendimento (" +
            "id_atendimento INTEGER PRIMARY KEY AUTOINCREMENT," +
            "id_professor INTEGER," +
            "data VARCHAR(15)," + "horario VARCHAR(10)," +
            "duracao VARCHAR(20)," + "disciplina VARCHAR(100)," +
            "tipo VARCHAR(100)," + "modalidade VARCHAR(30)," +
            "local_link VARCHAR(200)," + "descricao VARCHAR(300)," +
            "observacoes VARCHAR(300)," + "situacao VARCHAR(40)," +
            "FOREIGN KEY (id_professor) REFERENCES professor(id_professor))";
    String tab_atendimento_aluno = "CREATE TABLE IF NOT EXISTS atendimento_aluno (" +
            "id_atendimento_aluno INTEGER PRIMARY KEY AUTOINCREMENT," +
            "id_atendimento INTEGER UNIQUE, " + "id_aluno INTEGER," + "presenca VARCHAR(20)," +
            "FOREIGN KEY (id_atendimento) REFERENCES atendimento(id_atendimento) ON DELETE CASCADE," +
            "FOREIGN KEY (id_aluno) REFERENCES aluno(id_aluno))";
    String tab_pos_atendimento = "CREATE TABLE IF NOT EXISTS pos_atendimento (" +
            "id_pos_atendimento INTEGER PRIMARY KEY AUTOINCREMENT," +
            "id_atendimento INTEGER UNIQUE," +
            "assunto_tratado VARCHAR(300)," +
            "observacoes VARCHAR(300)," +
            "motivo_cancelamento VARCHAR(300)," +
            "FOREIGN KEY (id_atendimento) REFERENCES atendimento(id_atendimento) ON DELETE CASCADE)";

    String tab_encaminhamento = "CREATE TABLE IF NOT EXISTS encaminhamento (" +
            "id_encaminhamento INTEGER PRIMARY KEY AUTOINCREMENT," +
            "id_aluno INTEGER," +
            "id_atendimento INTEGER," +
            "descricao VARCHAR(300)," +
            "data VARCHAR(15)," +
            "situacao VARCHAR(30)," +
            "FOREIGN KEY (id_aluno) REFERENCES aluno(id_aluno)," +
            "FOREIGN KEY (id_atendimento) REFERENCES atendimento(id_atendimento))";

    String tab_pendencia = "CREATE TABLE IF NOT EXISTS pendencia (" +
            "id_pendencia INTEGER PRIMARY KEY AUTOINCREMENT," +
            "id_atendimento INTEGER," +
            "descricao VARCHAR(300)," +
            "data_limite VARCHAR(15)," +
            "situacao VARCHAR(30)," +
            "FOREIGN KEY (id_atendimento) REFERENCES atendimento(id_atendimento))";


    public BancoDados(Context contexto) {
        super(contexto, "bancoatendimento", null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

        sqLiteDatabase.execSQL(tab_professor);
        sqLiteDatabase.execSQL(tab_usuario);
        sqLiteDatabase.execSQL(tab_curso);
        sqLiteDatabase.execSQL(tab_aluno);
        sqLiteDatabase.execSQL(tab_atendimento);
        sqLiteDatabase.execSQL(tab_atendimento_aluno);
        sqLiteDatabase.execSQL(tab_pos_atendimento);
        sqLiteDatabase.execSQL(tab_encaminhamento);
        sqLiteDatabase.execSQL(tab_pendencia);

        sqLiteDatabase.execSQL("INSERT OR IGNORE INTO curso (nome) VALUES ('Análise e Desenvolvimento de Sistemas')");
        sqLiteDatabase.execSQL("INSERT OR IGNORE INTO curso (nome) VALUES ('Administração')");
        sqLiteDatabase.execSQL("INSERT OR IGNORE INTO curso (nome) VALUES ('Agronomia')");
        sqLiteDatabase.execSQL("INSERT OR IGNORE INTO curso (nome) VALUES ('Gestão Pública')");
        sqLiteDatabase.execSQL("INSERT OR IGNORE INTO curso (nome) VALUES ('Licenciatura em Ciências Biológicas')");
    }
    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int versaoAntiga, int versaoNova) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS pendencia");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS encaminhamento");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS atendimento_aluno");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS pos_atendimento");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS atendimento");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS aluno");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS usuario");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS professor");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS curso");

        onCreate(sqLiteDatabase);
    }
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }
}

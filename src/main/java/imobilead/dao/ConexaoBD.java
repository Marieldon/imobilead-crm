package imobilead.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBD {

    private static final String URL = "jdbc:sqlite:crm.db";

    public static Connection conectar() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void criarTabelas() throws SQLException {
        try (Connection conn = conectar();
             Statement st = conn.createStatement()) {

            st.execute("""
               
                    CREATE TABLE IF NOT EXISTS status_funil (
                                                         id   INTEGER PRIMARY KEY AUTOINCREMENT,
                                                         nome TEXT NOT NULL UNIQUE)
                """);

            st.execute("""
               
                    CREATE TABLE IF NOT EXISTS imovel (
                                                   id     INTEGER PRIMARY KEY AUTOINCREMENT,
                                                   morada TEXT NOT NULL,
                                                   tipo   TEXT NOT NULL,
                                                   valor  REAL)
                """);

            st.execute("""
                
                    CREATE TABLE IF NOT EXISTS usuario (
                                                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                                                    nome         TEXT NOT NULL,
                                                    cpf          TEXT NOT NULL UNIQUE,
                                                    senha_hash   TEXT NOT NULL,
                                                    perfil       TEXT NOT NULL,
                                                    departamento TEXT,
                                                    licenca_ami  TEXT
                                                    )
                """);

            st.execute("""
                
                    CREATE TABLE IF NOT EXISTS cliente (
                                                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                                                    id_corretor      INTEGER NOT NULL,
                                                    nome             TEXT NOT NULL,
                                                    orcamento_maximo REAL,
                                                    classificacao    TEXT,
                                                    telefone         TEXT,
                                                    email            TEXT,
                                                    caminho_foto     TEXT,
                                                    FOREIGN KEY (id_corretor) REFERENCES usuario(id))
                """);

            st.execute("""
                
                    CREATE TABLE IF NOT EXISTS oportunidade (
                                                         id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                                                         id_cliente          INTEGER NOT NULL,
                                                         id_imovel           INTEGER NOT NULL,
                                                         id_status_funil     INTEGER NOT NULL,
                                                         valor_proposta      REAL,
                                                         data_prevista       TEXT,
                                                         justificativa_perda TEXT,
                                                         FOREIGN KEY (id_cliente) REFERENCES cliente(id),
                                                         FOREIGN KEY (id_imovel) REFERENCES imovel(id),
                                                         FOREIGN KEY (id_status_funil) REFERENCES status_funil(id))
                """);

            st.execute("""
               
                    CREATE TABLE IF NOT EXISTS anexo (
                                                  id              INTEGER PRIMARY KEY AUTOINCREMENT,
                                                  id_oportunidade INTEGER,
                                                  id_cliente      INTEGER,
                                                  nome_original   TEXT NOT NULL,
                                                  caminho_arquivo TEXT NOT NULL,
                                                  tipo            TEXT,
                                                  tamanho_bytes   INTEGER,
                                                  data_envio      TEXT,
                                                  FOREIGN KEY (id_oportunidade) REFERENCES oportunidade(id),
                                                  FOREIGN KEY (id_cliente) REFERENCES cliente(id))
                """);


            st.execute("INSERT OR IGNORE INTO status_funil (nome) VALUES ('NOVO_LEAD')");
            st.execute("INSERT OR IGNORE INTO status_funil (nome) VALUES ('VISITA_AGENDADA')");
            st.execute("INSERT OR IGNORE INTO status_funil (nome) VALUES ('PROPOSTA_ENVIADA')");
            st.execute("INSERT OR IGNORE INTO status_funil (nome) VALUES ('NEGOCIACAO')");
            st.execute("INSERT OR IGNORE INTO status_funil (nome) VALUES ('FECHADO_GANHO')");
            st.execute("INSERT OR IGNORE INTO status_funil (nome) VALUES ('PERDIDO')");
        }
    }
}
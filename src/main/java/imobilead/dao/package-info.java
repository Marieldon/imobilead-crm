/**
 * CAMADA DE PERSISTENCIA (acesso a dados).
 *
 * O que fica aqui: a classe que abre a conexao com o SQLite e um DAO
 * (Data Access Object) por tabela, com os comandos SQL de inserir, buscar,
 * atualizar e remover.
 *
 * Regras desta camada:
 * - E o UNICO lugar do sistema que escreve SQL ou usa java.sql.
 * - NAO contem regra de negocio (nao decide se uma transicao do funil e valida,
 *   nem quem pode excluir): so le e grava.
 * - NAO conhece a interface grafica.
 * - Quem chama os DAOs e a camada de servico, nunca a interface.
 */
package imobilead.dao;

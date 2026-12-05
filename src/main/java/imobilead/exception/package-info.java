/**
 * EXCECOES PERSONALIZADAS DO CRM (Tema 6).
 *
 * O que fica aqui: classes que estendem Exception ou RuntimeException e dao nome
 * aos erros do dominio (ex.: uma transicao invalida no funil, um registro nao
 * encontrado, um acesso negado para o perfil).
 *
 * Como sao usadas:
 * - O model e o service LANCAM essas excecoes quando uma regra e violada.
 * - A interface CAPTURA com try/catch e mostra a mensagem ao usuario.
 *
 * Decisao a tomar (e saber justificar): cada excecao sera checked
 * (extends Exception) ou unchecked (extends RuntimeException)? Por que?
 */
package imobilead.exception;

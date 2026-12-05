/**
 * CAMADA DE APRESENTACAO (interface grafica em JavaFX).
 *
 * O que fica aqui: as telas (login, clientes, funil kanban, usuarios, anexos).
 *
 * Regras desta camada:
 * - So exibe dados e captura acoes do usuario.
 * - Conversa APENAS com o pacote service (nunca com dao nem com SQL).
 * - Nao decide regras de negocio: pede ao servico e mostra o resultado
 *   ou a mensagem da excecao lancada.
 */
package imobilead.view;

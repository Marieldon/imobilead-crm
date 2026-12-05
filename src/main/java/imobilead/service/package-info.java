/**
 * CAMADA DE NEGOCIO (servicos).
 *
 * O que fica aqui: as classes de servico que a interface chama. Elas aplicam as
 * regras do CRM e depois pedem aos DAOs para ler ou gravar.
 *
 * Responsabilidades desta camada:
 * - Validacao de dados (campos obrigatorios, e-mail, telefone, valores).
 * - Regras do funil de vendas (definidas na Parte 1).
 * - Autenticacao e controle de acesso por perfil (quem pode fazer o que).
 * - Registro de logs de atividades.
 *
 * Regras desta camada:
 * - Avisa erros lancando excecoes (pacote exception), nunca com println.
 * - NAO escreve SQL: delega ao pacote dao.
 * - NAO usa nenhuma classe do JavaFX.
 */
package imobilead.service;

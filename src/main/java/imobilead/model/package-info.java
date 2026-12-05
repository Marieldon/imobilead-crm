/**
 * CAMADA DE MODELO (entidades do dominio).
 *
 * O que fica aqui: as classes que representam os conceitos do CRM
 * (Cliente, Oportunidade, Imovel, StatusFunil, Utilizador e subclasses, e as
 * novas entidades da Parte 2).
 *
 * Regras desta camada:
 * - Atributos privados, acesso por getters/setters (encapsulamento).
 * - Pode conter regras que pertencem ao proprio objeto (ex.: a transicao do funil
 *   dentro de Oportunidade).
 * - NAO conhece banco de dados, SQL, arquivos nem telas.
 * - NAO usa System.out.println para avisar erros: lanca excecoes.
 */
package imobilead.model;

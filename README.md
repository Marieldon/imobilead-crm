# ImobiLead CRM

CRM desktop para imobiliárias: clientes, imóveis e funil de vendas, com login por perfil (ADMIN e CORRETOR).
Projeto do TDE de Programação Orientada a Objetos, Parte 2.

**Grupo:** Marieldon Santos, Messias Gabriel, Gabriel Chalegre e João Pedro Amaral
**Professor:** João Matheus

## Tecnologias

- Java 17
- JavaFX 21 (interface)
- SQLite com JDBC (banco)
- Maven (build e dependências)

## Como rodar

Pré-requisitos: JDK 17 ou mais recente e Maven (ou o IntelliJ, que já traz o Maven).

```
mvn javafx:run
```

No IntelliJ, também dá para abrir o projeto e rodar a classe `imobilead.Launcher`.

Na primeira execução o programa cria sozinho o banco (`crm.db`) e um administrador inicial:

| CPF | Senha |
|---|---|
| 00000000000 | admin123 |

## Estrutura

```
src/main/java/imobilead/
├── Launcher.java   ponto de entrada: prepara o banco e abre a interface
├── view/           telas JavaFX
├── service/        regras de negócio, permissões, sessão e log
├── dao/            acesso ao banco (JDBC) e aos arquivos em disco
├── model/          entidades do domínio
└── exception/      RegraNegocioException
```

## Arquivos gerados ao rodar

Ficam fora do repositório (veja o `.gitignore`):

- `crm.db`: banco SQLite
- `log.txt`: registro das ações (data | usuário | ação)
- `fotos/` e `anexos/`: arquivos enviados pelos usuários

# D'AMN SPA

Projeto Integrador — Linguagem de Programação I (TEC.2864)
IFSul · Técnico Integrado em Informática

**Integrantes:** Alanis Alejandra Rondón, Daniel Hernandes Benittes, Kleberson Couto, Maria Rita Winck e Natasha de Oliveira

## Tema

Sistema de console para um spa: cadastra os clientes, os funcionários, os serviços, as salas, as habilitações, as sessões, os pagamentos, e gera relatórios de histórico e de faturamento.

```
cliente 1 ──── N sessao N ──── 1 funcionario
                   │
                   ├─── N ──── 1 servico
                   │
                   ├─── N ──── 1 sala
                   │
                   └─── 1 ──── 0..1 pagamento
```

## Como rodar

1. **Banco:** abra o `banco/damn_spa` no MySQL Workbench e execute tudo (raio ⚡). Ele cria o banco `damn_spa`, as 6 tabelas (com uma tabela associativa adicional, que relaciona funcionário e serviço, chamada habilitacao_servico) e os dados de teste. Rodar de novo apaga e recria tudo.
2. **Driver:** adicione o `mysql-connector-j` (arquivo `.jar`) às bibliotecas do projeto na IDE. Veja `lib/LEIA-ME.txt`.
3. **Conexão:** em `src/conexao/ConexaoBD.java`, troque `SENHA` (e `USUARIO`, se precisar) pelos dados do MySQL da sua máquina.
4. **Executar:** rode a classe `Main`.

Pelo terminal, com o `.jar` do driver dentro de `lib/`:

```
javac -encoding UTF-8 -d out src/Main.java src/conexao/*.java src/modelo/*.java src/dao/*.java src/visao/*.java
java -cp "out:lib/*" Main        (Linux/Mac)
java -cp "out;lib/*" Main        (Windows)
```

## Tabelas com CRUD

Todas as 6 tabelas têm cadastrar, listar todos, buscar por id, alterar e excluir:

| Tabela        | Chave estrangeira                                           | Menu             |
| `cliente`     |         ---                                                 | 1 - Clientes     |
| `funcionario` |  *(possui opções extras: adicionar/remover habilitação)     | 2 - Funcionarios |
| `servico`     |         ---                                                 | 3 - Servicos     |
| `sala`        |         ---                                                 | 4 - Salas        |
| `sessao`      | `cliente_id`, `funcionario_id`, `id_servico`, `numero_sala` | 5 - Sessões      |
| `pagamento`   | `id_sessao` -> sessao                                       | 6 - Pagamentos   |

*(No script do banco, a tabela associativa `habilitacao_servico` possui chaves estrangeiras `id_funcionario` e `id_servico`, porém em Java é gerenciada diretamente pelo menu Funcionário).

No cadastro de cliente e de sessao, o sistema mostra a lista de clientes / funcionarios / servicos / sessoes para o usuário escolher o id.

## Consultas extras (menu 7 - Relatórios)

| Opção | O que faz                                            | SQL usado | Onde está |
| 1     | Sessões cadastradas | `INNER JOIN` e `LEFT JOIN` de 5 tabelas + `ORDER BY` | `SessaoDAO.listarTodos`, `RelatorioSessao` |
| 2     | Sessões e faturamento por funcionário | `LEFT JOIN` de 4 tabelas + `COUNT` + `SUM` (`CASE WHEN` / `COALESCE`) + `GROUP BY` + `ORDER BY` | `SessaoDAO.resumoPorFuncionario`, `RelatorioFaturamento` |
| 3     | Histórico de sessões de um cliente | `INNER JOIN` e `LEFT JOIN` (5 tabelas) + `WHERE` + `ORDER BY` | `SessaoDAO.listarPorCliente`, `RelatorioHistoricoCliente` |
| 4     | Serviços e funcionários mais solicitados | `LEFT JOIN` + `COUNT` + `SUM` (`COALESCE`) + `GROUP BY` + `ORDER BY` + `LIMIT` | `SessaoDAO.listarFuncionariosMaisSolicitados`, `SessaoDAO.listarServicosMaisSolicitados`, `RelatorioServicosEFuncionariosMaisSolicitados` |


## Mudanças no banco

- Foi acrescentado o `SET NAMES utf8mb4` no início do script, para os acentos dos dados de teste não se corromperem.
- Adição de `AUTO-INCREMENT` em todos os id's das tabelas no banco de dados, para facilitar os cadastros.


## Onde está cada requisito de orientação a objetos

| Conceito       | Onde     |
| Encapsulamento | Todas as classes de `modelo`: atributos `private`, getters/setters, construtor vazio e com parâmetros, `toString()` |
| Composição | `Sessao` tem `Cliente`, `Funcionario`, `Servico` e `Sala`; `Pagamento` tem `Sessao`; `Funcionario` e `Servico` possuem listas de habilitações (as chaves estrangeiras viram objetos) |
| Interface | `visao.Relatorio` (`getTitulo()` e `gerar()`), implementada pelas 4 consultas extras |
| Herança + classe abstrata | `Pessoa` (abstrata) → `Cliente` e `Funcionario`; `MenuBase` (abstrata) → `MenuCrud` (abstrata) → `MenuCliente`, `MenuFuncionario`, `MenuServico`, `MenuSala`, `MenuSessao`, `MenuPagamento` |
| Polimorfismo | `Pessoa.toString()` chama `getTipo()` e `detalhes()` de cada subclasse; `MenuPrincipal` guarda os menus num vetor `MenuBase[]` e chama `executar()`; `MenuRelatorios` guarda os relatórios num vetor `Relatorio[]` e chama `gerar()` |
| Sobrescrita | `MenuPrincipal.textoSair()` troca "Voltar" por "Sair"; cada menu sobrescreve `cadastrar()`, `listar()`... de `MenuCrud`; `MenuFuncionario` sobrescreve `mostrarOpcoes()` e `tratarOpcao()` para incluir habilitações |
| `static` e constantes | `ConexaoBD.getConexao()`, `URL`/`USUARIO`/`SENHA`, `Sessao.FORMATO_DATA_HORA`, métodos de leitura da classe `Entrada` e de escolha da classe `Selecao` |


## Camadas

```
src/
├── Main.java              testa a conexão e abre o menu principal
├── conexao/ConexaoBD      única classe que abre conexão
├── modelo/                Pessoa, Cliente, Funcionario, Servico, Sala, Sessao, Pagamento
├── dao/                   um DAO por tabela principal (incluindo queries da tabela associativa); todo o SQL fica aqui
└── visao/                 tudo que conversa com o usuário
    ├── Entrada            leitura do teclado (métodos static)
    ├── Selecao            escolher cliente / funcionario / servico / sala / sessao / pagamento
    ├── MenuBase, MenuCrud superclasses abstratas dos menus
    ├── MenuPrincipal + um menu por tabela
    └── Relatorio          interface + MenuRelatorios + um relatório por consulta extra
```

Não há SQL fora de `dao`, nem `Scanner`/`System.out` dentro de `dao`.

## Tratamento de erros

- Letra no lugar de número, peso/valor negativo, data em formato errado e campo obrigatório vazio: o sistema avisa e pergunta de novo.
- Id que não existe: mensagem "Nenhum ... encontrado".
- Excluir cliente/funcionario com sessoes, ou sessoes com pagamentos: o MySQL recusa (chave estrangeira) e o sistema explica o motivo.
- Habilitação duplicada: o sistema verifica antes de inserir se o funcionário já está habilitado no serviço.
- Data e hora de sessao repetidas: o MySQL recusa (UNIQUE) e o sistema avisa.
- MySQL desligado ou senha errada: o `Main` avisa ao abrir e encerra.
- Toda exclusão pede confirmação (S/N).

## Roteiro da demonstração

1. Relatórios → 2: faturamento por funcionário.
2. Serviço → Cadastrar e digitar uma letra no valor para mostrar o tratamento.
3. Funcionário → Adicionar habilitação vinculando o novo serviço a um funcionário.
4. Sessão → Cadastrar uma sessão para esse serviço e funcionário.
5. Relatórios → 3: histórico de sessões de um cliente.
6. Cliente → Excluir o mesmo cliente: o sistema bloqueia porque ele tem sessão vinculada.
7. Funcionário → Alterar um telefone (Enter mantém os outros campos).
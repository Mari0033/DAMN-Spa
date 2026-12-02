# D'AMN SPA

Projeto Integrador — Linguagem de Programação I (TEC.2864)
IFSul · Técnico Integrado em Informática

**Integrantes:** Alanis Alejandra Rondón, Daniel Hernandez Benittes, Kleberson Couto, Maria Rita Winck e Natasha de Oliveira

## Tema

Sistema de console para um spa: cadastra os clientes, os funcionários, os serviços, as salas, as sessões, os pagamentos, e gera relatórios de histórico e de faturamento.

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
| `funcionario` |         ---                                                 | 2 - Funcionarios |
| `servico`     |         ---                                                 | 3 - Servicos     |
| `sala`        |                                                             | 4 - Salas        |
| `sessao`      | `cliente_id`, `funcionario_id`, `id_servico`, `numero_sala` | 5 - Sessões      |
| `pagamento`   | `id_sessao` -> sessao                                       | 6 - Pagamentos   |

No cadastro de cliente e de sessao, o sistema mostra a lista de clientes / funcionarios / servicos / sessoes para o usuário escolher o id.

## Consultas extras (menu 7 - Relatórios)

| Opção | O que faz                                            | SQL usado | Onde está |
| 1     | Histórico de consultas de um animal, com o total gasto | `JOIN` de 4 tabelas + `WHERE` + `ORDER BY` | `ConsultaDAO.listarPorAnimal`, `RelatorioHistoricoAnimal` |
| 2     | Quantas consultas cada veterinário atendeu e quanto faturou | `LEFT JOIN` + `COUNT` + `SUM` + `GROUP BY` | `ConsultaDAO.resumoPorVeterinario`, `RelatorioFaturamento` |
| 3     | Animais pelo nome (ou parte do nome) do tutor | `JOIN` + `LIKE` | `AnimalDAO.buscarPorNomeTutor`, `RelatorioAnimaisPorTutor` |

## Mudanças no banco

Foi acrescentado o `SET NAMES utf8mb4` no início do script, para os acentos dos dados de teste não se corromperem e os atributos da tabela sessao (data e horario) foram unidos em um só atributo (dataHora) a fim de facilitar sua consulta.

## Onde está cada requisito de orientação a objetos

| Conceito | Onde |
| --- | --- |
| Encapsulamento | Todas as classes de `modelo`: atributos `private`, getters/setters, construtor vazio e com parâmetros, `toString()` |
| Composição | `Animal` tem um `Tutor`; `Consulta` tem um `Animal` e um `Veterinario` (as chaves estrangeiras viram objetos) |
| Interface | `visao.Relatorio` (`getTitulo()` e `gerar()`), implementada pelas 3 consultas extras: `RelatorioHistoricoAnimal`, `RelatorioFaturamento`, `RelatorioAnimaisPorTutor` |
| Herança + classe abstrata | `Pessoa` (abstrata) → `Tutor` e `Veterinario`; `MenuBase` (abstrata) → `MenuCrud` (abstrata) → `MenuTutor`, `MenuAnimal`, `MenuVeterinario`, `MenuConsulta` |
| Polimorfismo | `Pessoa.toString()` chama `getTipo()` e `detalhes()` de cada subclasse; `MenuPrincipal` guarda os menus num vetor `MenuBase[]` e chama `executar()`; `MenuRelatorios` guarda os relatórios num vetor `Relatorio[]` e chama `gerar()` |
| Sobrescrita | `MenuPrincipal.textoSair()` troca "Voltar" por "Sair"; cada menu sobrescreve `cadastrar()`, `listar()`... de `MenuCrud` |
| `static` e constantes | `ConexaoBD.getConexao()`, `URL`/`USUARIO`/`SENHA`, `Consulta.FORMATO_DATA_HORA`, métodos de leitura da classe `Entrada` e de escolha da classe `Selecao` |

## Camadas

```
src/
├── Main.java              testa a conexão e abre o menu principal
├── conexao/ConexaoBD      única classe que abre conexão
├── modelo/                Pessoa, Cliente, Funcionario, Servico, Sala, Sessao, Pagamento
├── dao/                   um DAO por tabela (ou por modelo, acima); todo o SQL fica aqui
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
- Excluir tutor com animais, ou animal com consultas: o MySQL recusa (chave estrangeira) e o sistema explica o motivo.
- CRMV repetido: o MySQL recusa (UNIQUE) e o sistema avisa.
- MySQL desligado ou senha errada: o `Main` avisa ao abrir e encerra.
- Toda exclusão pede confirmação (S/N).

## Roteiro da demonstração

1. Relatórios → 3: faturamento por veterinário.
2. Servico → Cadastrar e digitar uma letra no valor para mostrar o tratamento.
3. Consultas → Cadastrar uma consulta para esse animal.
4. Relatórios → 1: histórico do animal recém-cadastrado.
5. Cliente → Excluir o mesmo cliente: o sistema bloqueia porque ele tem consulta.
6. Funcionario → Alterar um telefone (Enter mantém os outros campos).
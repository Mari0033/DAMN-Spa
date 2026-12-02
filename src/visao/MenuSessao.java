package visao;

import dao.FuncionarioDAO;
import dao.SessaoDAO;
import modelo.Cliente;
import modelo.Sessao;
import modelo.Funcionario;
import modelo.Servico;
import modelo.Sala;
import modelo.Pagamento;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class MenuSessao extends MenuCrud {
    private FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
    private final SessaoDAO dao = new SessaoDAO();

    @Override
    protected String titulo() {
        return "Sessões";
    }

    @Override
    protected void cadastrar() throws SQLException {
        Cliente cliente = Selecao.escolherCliente();
        if (cliente == null) {
            System.out.println("Cadastro cancelado.");
            return;
        }
        Funcionario func = Selecao.escolherFuncionario();
        if (func == null) {
            System.out.println("Cadastro cancelado.");
            return;
        }
        Servico serv = Selecao.escolherServico();
        if (serv == null) {
            System.out.println("Cadastro cancelado.");
            return;
        }

        if (!funcionarioDAO.verificarHabilitacao(func.getId(), serv.getId())) {
            System.out.println("Erro: O funcionário " + func.getNome() + " não é habilitado para realizar " + serv.getNome());
            System.out.println("Cadastro cancelado.");
            return;
        }

        Sala sala = Selecao.escolherSala();
        if (sala == null) {
            System.out.println("Cadastro cancelado.");
            return;
        }
        LocalDateTime dataHora = Entrada.lerDataHora("Data e hora (dd/mm/aaaa hh:mm): ");
        if (!Sessao.horarioValido(dataHora)) {
            System.out.println("Data ou hora inválida (Os horários permitidos são: 07:00, 08:30, 10:00, 11:30, 13:00, 14:30, 16:00, 17:30, 19:00 e 20:30). Cadastro cancelado.");
            return;
        }
        
        Sessao sessao = new Sessao(cliente, func, serv, sala, dataHora);

        String formaPag = Entrada.lerTextoOpcional("Forma de pagamento (deixe vazio se ainda não foi pago): ");
        Pagamento pag = null;
        if (formaPag != null && !formaPag.isBlank()) {
            pag = new Pagamento(formaPag);
        }
        sessao.setPagamento(pag);

        dao.inserir(sessao);
        System.out.println("Sessão cadastrada com sucesso.");
    }

    @Override
    protected void listar() throws SQLException {
        List<Sessao> sessoes = dao.listarTodos();
        if (sessoes.isEmpty()) {
            System.out.println("Nenhuma sessão cadastrada.");
            return;
        }
        for (Sessao s : sessoes) {
            System.out.println(s);
        }
        System.out.println("Total: " + sessoes.size());
    }

    @Override
    protected void buscar() throws SQLException {
        int id = Entrada.lerInteiro("Id da sessão: ");
        Sessao sessao = dao.buscarPorId(id);
        if (sessao == null) {
            System.out.println("Nenhuma sessão encontrada com o id " + id + ".");
        } else {
            System.out.println(sessao);
        }
    }

    @Override
    protected void alterar() throws SQLException {
        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id da sessão a alterar: ");
        Sessao sessao = dao.buscarPorId(id);
        if (sessao == null) {
            System.out.println("Nenhuma sessão encontrada com o id " + id + ".");
            return;
        }
        System.out.println("Enter mantém o valor atual.");

        LocalDateTime novaDataHora = Entrada.lerDataHoraOuManter("Trocar data e hora? Atual:", sessao.getDataHora());
        if (!Sessao.horarioValido(novaDataHora)) {
            System.out.println("Data ou hora inválida (Os horários permitidos são: 07:00, 08:30, 10:00, 11:30, 13:00, 14:30, 16:00, 17:30, 19:00 e 20:30). Cadastro cancelado.");
            return;
        }

        if (Entrada.confirmar("Trocar o cliente (atual: " + sessao.getCliente().getNome() + ")?")) {
            Cliente novo = Selecao.escolherCliente();
            if (novo != null) {
                sessao.setCliente(novo);
            }
        }
        if (Entrada.confirmar("Trocar o funcionário (atual: " + sessao.getFuncionario().getNome() + ")?")) {
            Funcionario novo = Selecao.escolherFuncionario();
            if (novo != null) {
                sessao.setFuncionario(novo);
            }
        }
        if (Entrada.confirmar("Trocar o serviço (atual: " + sessao.getServico().getNome() + ")?")) {
            Servico novo = Selecao.escolherServico();
            if (novo != null) {
                sessao.setServico(novo);
            }
        }
        if (Entrada.confirmar("Trocar a sala (atual: Nº" + sessao.getSala().getNumero() + ")?")) {
            Sala nova = Selecao.escolherSala();
            if (nova != null) {
                sessao.setSala(nova);
            }
        }
        String statusPag = (sessao.getPagamento() != null) 
        ? sessao.getPagamento().getForma() 
        : "Não pago (em aberto)";

        if (Entrada.confirmar("Alterar pagamento (atual: " + statusPag + ")?")) {
            String novaForma = Entrada.lerTextoOpcional("Nova forma de pagamento (enter para remover/deixar em aberto): ");
    
            if (novaForma == null || novaForma.isBlank()) {
                sessao.setPagamento(null);
            } else if (sessao.getPagamento() == null) {
                Pagamento novoPag = new Pagamento(novaForma);
                novoPag.setIdSessao(sessao.getId());
                sessao.setPagamento(novoPag);
            } else {
                sessao.getPagamento().setForma(novaForma);
            }
        }

        dao.atualizar(sessao);
        System.out.println("Sessão alterada com sucesso.");
    }

    @Override
    protected void excluir() throws SQLException {
        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id da sessão a excluir: ");
        Sessao sessao = dao.buscarPorId(id);
        if (sessao == null) {
            System.out.println("Nenhuma sessão encontrada com o id " + id + ".");
            return;
        }
        System.out.println(sessao);
        if (Entrada.confirmar("Tem certeza que deseja excluir?")) {
            dao.excluir(id);
            System.out.println("Sessão excluída com sucesso.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }
}

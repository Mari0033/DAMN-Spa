package visao;

import dao.PagamentoDAO;
import dao.SessaoDAO;
import modelo.Pagamento;

import java.sql.SQLException;
import java.util.List;

public class MenuPagamento extends MenuCrud {
    private final SessaoDAO sessaoDAO = new SessaoDAO();
    private final PagamentoDAO dao = new PagamentoDAO();

    @Override
    protected String titulo() {
        return "Pagamentos";
    }

    @Override
    protected void cadastrar() throws SQLException {
        int idSessao = Entrada.lerInteiro("Id da sessão: ");

        if (sessaoDAO.buscarPorId(idSessao) == null) {
            System.out.println("Nenhuma sessão encontrada com o id " + idSessao + ".");
            return;
        }

        if (dao.buscarPorId(idSessao) != null) {
            System.out.println("Já existe um pagamento cadastrado para essa sessão.");
            return;
        }

        String forma = lerFormaPagamento();

        if (forma == null) {
            System.out.println("Opção inválida.");
            return;
        }

        Pagamento pagamento = new Pagamento(forma);

        dao.inserir(idSessao, pagamento.getForma());
        System.out.println("Pagamento cadastrado com sucesso.");
    }

    @Override
    protected void listar() throws SQLException {
        List<Pagamento> pagamentos = dao.listarTodos();

        if (pagamentos.isEmpty()) {
            System.out.println("Nenhum pagamento cadastrado.");
            return;
        }

        for (Pagamento p : pagamentos) {
            System.out.println("Sessão #" + p.getIdSessao() + " | Forma de pagamento: " + p.getForma());
        }

        System.out.println("Total: " + pagamentos.size());
    }

    @Override
    protected void buscar() throws SQLException {
        int idSessao = Entrada.lerInteiro("Id da sessão: ");

        Pagamento pagamento = dao.buscarPorId(idSessao);

        if (pagamento == null) {
            System.out.println("Nenhum pagamento encontrado para essa sessão.");
        } else {
            System.out.println("Forma de pagamento: " + pagamento.getForma());
        }
    }

    @Override
    protected void alterar() throws SQLException {
        System.out.println();
        listar();
        int idSessao = Entrada.lerInteiro("Id da sessão do pagamento: ");

        Pagamento pagamento = dao.buscarPorId(idSessao);

        if (pagamento == null) {
            System.out.println("Nenhum pagamento encontrado para essa sessão.");
            return;
        }

        System.out.println("Forma atual: " + pagamento.getForma());

        String forma = lerFormaPagamento();

        if (forma == null) {
            System.out.println("Opção inválida.");
            return;
        }

        pagamento.setForma(forma);

        dao.atualizar(idSessao, forma);
        System.out.println("Pagamento alterado com sucesso.");
    }

    @Override
    protected void excluir() throws SQLException {
        System.out.println();
        listar();
        int idSessao = Entrada.lerInteiro("Id da sessão do pagamento: ");

        Pagamento pagamento = dao.buscarPorId(idSessao);

        if (pagamento == null) {
            System.out.println("Nenhum pagamento encontrado para essa sessão.");
            return;
        }

        System.out.println("Forma de pagamento: " + pagamento.getForma());

        if (Entrada.confirmar("Tem certeza que deseja excluir?")) {
            dao.excluir(idSessao);
            System.out.println("Pagamento excluído com sucesso.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    private String lerFormaPagamento() {
        System.out.println("Formas de pagamento:");
        System.out.println("1 - Crédito");
        System.out.println("2 - Débito");
        System.out.println("3 - Pix");
        System.out.println("4 - Dinheiro");

        int opcao = Entrada.lerInteiro("Escolha a forma de pagamento: ");

        return switch (opcao) {
            case 1 -> "Crédito";
            case 2 -> "Débito";
            case 3 -> "Pix";
            case 4 -> "Dinheiro";
            default -> null;
        };
    }
}
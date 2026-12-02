package visao;

import dao.ServicoDAO;
import modelo.Funcionario;
import modelo.Servico;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuServico extends MenuCrud {

    private final ServicoDAO dao = new ServicoDAO();

    @Override
    protected String titulo() {
        return "Serviços";
    }

    @Override
    protected void cadastrar() throws SQLException {

        String nome = Entrada.lerTextoObrigatorio("Nome do serviço: ");
        String categoria = Entrada.lerTextoObrigatorio("Categoria: ");
        int duracaoMinutos = Entrada.lerInteiro("Duração em minutos: ");
        double valor = Entrada.lerDouble("Valor do serviço: ");

        Servico servico = new Servico();
        servico.setNome(nome);
        servico.setCategoria(categoria);
        servico.setDuracaoMinutos(duracaoMinutos);
        servico.setValor(valor);

        dao.inserir(servico);
        System.out.println("Serviço e habilitações cadastrados com sucesso.");
    }

    @Override
    protected void listar() throws SQLException {
        List<Servico> servicos = dao.listarTodos();
        if (servicos.isEmpty()) {
            System.out.println("Nenhum serviço cadastrado.");
            return;
        }

        for (Servico s : servicos) {
            System.out.println(s);
        }

        System.out.println("Total: " + servicos.size());
    }

    @Override
    protected void buscar() throws SQLException {
        int id = Entrada.lerInteiro("Id do serviço: ");
        Servico servico = dao.buscarPorId(id);
        if (servico == null) {
            System.out.println("Nenhum serviço encontrado com o id " + id + ".");
        } else {
            System.out.println(servico);
        }
    }

    @Override
    protected void alterar() throws SQLException {

        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id do serviço a alterar: ");
        Servico servico = dao.buscarPorId(id);
        if (servico == null) {
            System.out.println("Nenhum serviço encontrado com o id " + id + ".");
            return;
        }

        System.out.println("Enter mantém o valor atual.");
        servico.setNome(
            Entrada.lerTextoOuManter("Nome", servico.getNome())
        );

        servico.setCategoria( 
            Entrada.lerTextoOuManter("Categoria", servico.getCategoria())
        );

        servico.setDuracaoMinutos(
            Entrada.lerInteiroOuManter("Duração em minutos", servico.getDuracaoMinutos())
        );

        servico.setValor(
            Entrada.lerDoubleOuManter("Valor", servico.getValor())
        );

        dao.atualizar(servico);

        System.out.println("Serviço alterado com sucesso.");
    }

    @Override
    protected void excluir() throws SQLException {
        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id do serviço a excluir: ");
        
        Servico servico = dao.buscarPorId(id);

        if (servico == null) {
            System.out.println("Nenhum serviço encontrado com o id " + id + ".");
            return;
        }

        System.out.println(servico);
        if (Entrada.confirmar("Tem certeza que deseja excluir?")) {
            dao.excluir(id);
            System.out.println("Serviço excluído com sucesso.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    @Override
    protected void mostrarOpcoes() {
        super.mostrarOpcoes();
        System.out.println("6 - Remover Habilitação");
        System.out.println("7 - Buscar Funcionários Habilitados");
    }

    @Override
    protected void tratarOpcao(int opcao) {
        try {
            switch (opcao) {
                case 6 -> buscarHabilitados();
                default -> super.tratarOpcao(opcao);
            }
        } catch (SQLException e) {
            tratarErroBanco(e);
        }
    }

    private void buscarHabilitados() throws SQLException {
        System.out.println();
        listar();
        int idServ = Entrada.lerInteiro("Id do serviço: ");

        if (dao.buscarPorId(idServ) == null) {
            System.out.println("Nenhum serviço encontrado com o id " + idServ + ".");
            return;
        }
        ArrayList<Funcionario> habilitados = ServicoDAO.buscarFuncionariosPorServico(idServ);

        if (habilitados.isEmpty()) {
            System.out.println("Nenhum funcionário habilitado para este serviço.");
        } else {
            System.out.println("\n--- Funcionários Habilitados ---");
            for (Funcionario f : habilitados) {
                System.out.println("[#" + f.getId() + "] " + f.getNome() + " - " + f.getCargo());
            }
        }
    }
}
package visao;

import dao.FuncionarioDAO;
import dao.ServicoDAO;
import modelo.Funcionario;
import modelo.Servico;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuFuncionario extends MenuCrud {

    private final FuncionarioDAO dao = new FuncionarioDAO();

    @Override
    protected String titulo() {
        return "Funcionários";
    }

    @Override
    protected void cadastrar() throws SQLException {
        String nome = Entrada.lerTextoObrigatorio("Nome: ");
        String telefone = Entrada.lerTextoObrigatorio("Telefone: ");
        String cargo = Entrada.lerTextoObrigatorio("Cargo: ");

        dao.inserir(new Funcionario(0, nome, telefone, cargo));
        System.out.println("Funcionário cadastrado com sucesso.");
    }

    @Override
    protected void listar() throws SQLException {
        List<Funcionario> funcionarios = dao.listarTodos();
        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado.");
            return;
        }
        for (Funcionario func : funcionarios) {
            System.out.println(func);
        }

        System.out.println("Total: " + funcionarios.size());
    }

    @Override
    protected void buscar() throws SQLException {
        int id = Entrada.lerInteiro("Id do funcionário: ");
        Funcionario func = dao.buscarPorId(id);
        if (func == null) {
            System.out.println("Nenhum funcionário encontrado com o id " + id + ".");
        } else {
            System.out.println(func);
        }
    }

    @Override
    protected void alterar() throws SQLException {
        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id do funcionário a alterar: ");
        Funcionario func = dao.buscarPorId(id);
        if (func == null) {
            System.out.println("Nenhum funcionário encontrado com o id " + id + ".");
            return;
        }

        System.out.println("Enter mantém o valor atual.");
        func.setNome(Entrada.lerTextoOuManter("Nome", func.getNome()));
        func.setTelefone(Entrada.lerTextoOuManter("Telefone", func.getTelefone()));
        func.setCargo(Entrada.lerTextoOuManter("Cargo", func.getCargo()));

        dao.atualizar(func);
        System.out.println("Funcionário alterado com sucesso.");
    }

    @Override
    protected void excluir() throws SQLException {
        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id do funcionário a excluir: ");
        Funcionario func = dao.buscarPorId(id);
        if (func == null) {
            System.out.println("Nenhum funcionário encontrado com o id " + id + ".");
            return;
        }

        System.out.println(func);
        if (Entrada.confirmar("Tem certeza que deseja excluir?")) {
            dao.excluir(id);
            System.out.println("Funcionário excluído com sucesso.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    @Override
    protected void mostrarOpcoes() {
    super.mostrarOpcoes();
    System.out.println("6 - Adicionar Habilitação");
    System.out.println("7 - Remover Habilitação");
    }

    @Override
    protected void tratarOpcao(int opcao) {
        try {
            switch (opcao) {
                case 6 -> adicionarHabilitacao();
                case 7 -> removerHabilitacao();
                default -> super.tratarOpcao(opcao);
            }
        } catch (SQLException e) {
            tratarErroBanco(e);
        }
    }

    private void adicionarHabilitacao() throws SQLException {
        System.out.println();
        listar();
        int idFunc = Entrada.lerInteiro("Id do funcionário: ");

        if (dao.buscarPorId(idFunc) == null) {
            System.out.println("Nenhum funcionário encontrado com o id #" + idFunc + ".");
            return;
        }

        ServicoDAO servicoDAO = new ServicoDAO();
        System.out.println("\n--- Serviços Disponíveis ---");
        for (Servico s : servicoDAO.listarTodos()) {
            System.out.println("[#" + s.getId() + "] " + s.getNome());
        }

        int idServ = Entrada.lerInteiro("Id do serviço para habilitar: ");
        if (servicoDAO.buscarPorId(idServ) == null) {
            System.out.println("Nenhum serviço encontrado com o id #" + idServ + ".");
            return;
        }

        if (dao.verificarHabilitacao(idFunc, idServ)) {
            System.out.println("Este funcionário já está habilitado para este serviço.");
            return;
        }

        if (dao.adicionarHabilitacao(idFunc, idServ)) {
            System.out.println("Habilitação adicionada com sucesso.");
        }
    }

    private void removerHabilitacao() throws SQLException {
        System.out.println();
        listar();
        int idServ = Entrada.lerInteiro("Id do serviço: ");

        if (dao.buscarPorId(idServ) == null) {
            System.out.println("Nenhum serviço encontrado com o id " + idServ + ".");
            return;
        }
        ArrayList<Funcionario> habilitados = ServicoDAO.buscarFuncionariosPorServico(idServ);

        if (habilitados.isEmpty()) {
            System.out.println("Nenhum funcionário habilitado neste serviço.");
            return;
        }

        System.out.println("\n--- Funcionários Habilitados neste Serviço ---");
        for (Funcionario f : habilitados) {
            System.out.println("[#" + f.getId() + "] " + f.getNome());
        }

        int idFunc = Entrada.lerInteiro("Id do funcionário para remover a habilitação: ");
        FuncionarioDAO funcDAO = new FuncionarioDAO();

        if (funcDAO.removerHabilitacao(idFunc, idServ)) {
            System.out.println("Habilitação removida com sucesso.");
        } else {
            System.out.println("Habilitação não encontrada para tal funcionário.");
        }
    }


}
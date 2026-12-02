package visao;

import dao.FuncionarioDAO;
import modelo.Funcionario;

import java.sql.SQLException;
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
}
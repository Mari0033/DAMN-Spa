package visao;

import dao.ClienteDAO;
import modelo.Cliente;

import java.sql.SQLException;
import java.util.List;

public class MenuCliente extends MenuCrud {

    private final ClienteDAO dao = new ClienteDAO();

    @Override
    protected String titulo() {
        return "Clientes";
    }

    @Override
    protected void cadastrar() throws SQLException {
        String nome = Entrada.lerTextoObrigatorio("Nome: ");
        String telefone = Entrada.lerTextoObrigatorio("Telefone: ");

        dao.inserir(new Cliente(0, nome, telefone));
        System.out.println("Cliente cadastrado com sucesso.");
    }

    @Override
    protected void listar() throws SQLException {
        List<Cliente> clientes = dao.listarTodos();
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        for (Cliente cliente : clientes) {
            System.out.println(cliente);
        }

        System.out.println("Total: " + clientes.size());
    }

    @Override
    protected void buscar() throws SQLException {
        int id = Entrada.lerInteiro("Id do cliente: ");
        Cliente cliente = dao.buscarPorId(id);
        if (cliente == null) {
            System.out.println("Nenhum cliente encontrado com o id " + id + ".");
        } else {
            System.out.println(cliente);
        }
    }

    @Override
    protected void alterar() throws SQLException {
        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id do cliente a alterar: ");
        Cliente cliente = dao.buscarPorId(id);
        if (cliente == null) {
            System.out.println("Nenhum cliente encontrado com o id " + id + ".");
            return;
        }

        System.out.println("Enter mantém o valor atual.");
        cliente.setNome(Entrada.lerTextoOuManter("Nome", cliente.getNome()));
        cliente.setTelefone(Entrada.lerTextoOuManter("Telefone", cliente.getTelefone()));

        dao.atualizar(cliente);
        System.out.println("Cliente alterado com sucesso.");
    }

    @Override
    protected void excluir() throws SQLException {
        System.out.println();
        listar();
        int id = Entrada.lerInteiro("Id do cliente a excluir: ");
        Cliente cliente = dao.buscarPorId(id);
        if (cliente == null) {
            System.out.println("Nenhum cliente encontrado com o id " + id + ".");
            return;
        }

        System.out.println(cliente);
        if (Entrada.confirmar("Tem certeza que deseja excluir?")) {
            dao.excluir(id);
            System.out.println("Cliente excluído com sucesso.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }
}
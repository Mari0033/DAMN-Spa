package visao;

import dao.SalaDAO;
import modelo.Sala;

import java.sql.SQLException;
import java.util.List;

public class MenuSala extends MenuCrud {

    private final SalaDAO dao = new SalaDAO();

    @Override
    protected String titulo() {
        return "Salas";
    }

    @Override
    protected String identificador() {
        return "número";
    }

    @Override
    protected void cadastrar() throws SQLException {
        int numero = Entrada.lerInteiro("Número da sala: ");

        if (dao.buscarPorId(numero) != null) {
            System.out.println("Já existe uma sala cadastrada com esse número.");
            return;
        }

        Sala sala = new Sala(numero);

        dao.inserir(sala);
        System.out.println("Sala cadastrada com sucesso.");
    }

    @Override
    protected void listar() throws SQLException {
        List<Sala> salas = dao.listarTodos();

        if (salas.isEmpty()) {
            System.out.println("Nenhuma sala cadastrada.");
            return;
        }

        for (Sala s : salas) {
            System.out.println("Sala Nº " + s.getNumero());
        }

        System.out.println("Total: " + salas.size());
    }

    @Override
    protected void buscar() throws SQLException {
        int numero = Entrada.lerInteiro("Número da sala: ");

        Sala sala = dao.buscarPorId(numero);

        if (sala == null) {
            System.out.println("Nenhuma sala encontrada com o número " + numero + ".");
        } else {
            System.out.println("Sala " + sala.getNumero());
        }
    }

    @Override
    protected void alterar() throws SQLException {
        System.out.println();
        listar();

        int numeroAntigo = Entrada.lerInteiro("Número da sala que deseja alterar: ");

        Sala sala = dao.buscarPorId(numeroAntigo);

        if (sala == null) {
            System.out.println("Nenhuma sala encontrada com esse número.");
            return;
        }

        int novoNumero = Entrada.lerInteiro("Novo número da sala: ");
        sala.setNumero(novoNumero);

        dao.atualizar(numeroAntigo, sala);
        System.out.println("Sala alterada com sucesso.");
    }

    @Override
    protected void excluir() throws SQLException {
        System.out.println();
        listar();

        int numero = Entrada.lerInteiro("Número da sala que deseja excluir: ");

        Sala sala = dao.buscarPorId(numero);

        if (sala == null) {
            System.out.println("Nenhuma sala encontrada com esse número.");
            return;
        }

        System.out.println("Número da sala: " + sala.getNumero());

        if (Entrada.confirmar("Tem certeza que deseja excluir?")) {
            dao.excluir(numero);
            System.out.println("Sala excluída com sucesso.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }
}
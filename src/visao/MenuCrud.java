package visao;

import java.sql.SQLException;

public abstract class MenuCrud extends MenuBase {
    protected abstract void cadastrar() throws SQLException;
    protected abstract void listar() throws SQLException;
    protected abstract void buscar() throws SQLException;
    protected abstract void alterar() throws SQLException;
    protected abstract void excluir() throws SQLException;

    protected String identificador() {
        return "id";
    }

    @Override
    protected void mostrarOpcoes() {
        System.out.println("1 - Cadastrar");
        System.out.println("2 - Listar todos");
        System.out.println("3 - Buscar por " + identificador());
        System.out.println("4 - Alterar");
        System.out.println("5 - Excluir");
    }

    @Override
    protected void tratarOpcao(int opcao) {
        try {
            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> listar();
                case 3 -> buscar();
                case 4 -> alterar();
                case 5 -> excluir();
                default -> System.out.println("Opção inválida.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (SQLException e) {
            if (opcao == 5 && violouRestricao(e)) {
                System.out.println("Não é possível excluir: existem registros ligados a este "
                        + "(ex.: cliente de uma sessão, sessão de um pagamento). Exclua-os antes.");
            } else {
                tratarErroBanco(e);
            }
        }
    }
}

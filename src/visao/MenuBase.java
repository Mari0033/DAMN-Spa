package visao;

import java.sql.SQLException;

public abstract class MenuBase {
    protected abstract String titulo();
    protected abstract void mostrarOpcoes();
    protected abstract void tratarOpcao(int opcao);

    protected String textoSair() {
        return "Voltar";
    }

    public void executar() {
        int opcao;
        do {
            System.out.println("\n=== " + titulo() + " ===");
            mostrarOpcoes();
            System.out.println("0 - " + textoSair());
            opcao = Entrada.lerInteiro("Opção: ");
            if (opcao != 0) {
                tratarOpcao(opcao);
            }
        } while (opcao != 0);
    }

    protected boolean violouRestricao(SQLException e) {
        return e.getSQLState() != null && e.getSQLState().startsWith("23");
    }

    protected void tratarErroBanco(SQLException e) {
        if (violouRestricao(e)) {
            System.out.println("O banco recusou a operação: valor repetido (ex.: Cliente já cadastrado) "
                    + "ou registro ligado a outra tabela.");
        } else {
            System.out.println("Erro ao acessar o banco de dados: " + e.getMessage());
        }
    }
}

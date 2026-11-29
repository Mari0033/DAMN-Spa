package visao;

import dao.SessaoDAO;
import modelo.ResumoFuncionario;

import java.sql.SQLException;

public class RelatorioFaturamento implements Relatorio {

    private final SessaoDAO dao = new SessaoDAO();

    @Override
    public String getTitulo() {
        return "Sessões e faturamento por funcionário";
    }

    @Override
    public void gerar() throws SQLException {
        System.out.println("\nFuncionario            | Sessões       | Faturado");
        for (ResumoFuncionario r : dao.resumoPorFuncionario()) {
            System.out.println(r);
        }
    }
}
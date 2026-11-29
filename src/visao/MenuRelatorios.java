package visao;

import java.sql.SQLException;

public class MenuRelatorios extends MenuBase {

    private final Relatorio[] relatorios = {
            new RelatorioSessao(),
            new RelatorioFaturamento(),
            new RelatorioHistoricoCliente(),
            new RelatorioServicosEFuncionariosMaisSolicitados()
    };

    @Override
    protected String titulo() {
        return "Relatórios";
    }

    @Override
    protected void mostrarOpcoes() {
        for (int i = 0; i < relatorios.length; i++) {
            System.out.println((i + 1) + " - " + relatorios[i].getTitulo());
        }
    }

    @Override
    protected void tratarOpcao(int opcao) {
        if (opcao < 1 || opcao > relatorios.length) {
            System.out.println("Opção inválida.");
            return;
        }
        try {
            relatorios[opcao - 1].gerar();
        } catch (SQLException e) {
            tratarErroBanco(e);
        }
    }
}

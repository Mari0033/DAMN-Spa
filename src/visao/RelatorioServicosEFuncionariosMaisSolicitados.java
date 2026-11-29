package visao;

import dao.SessaoDAO;
import modelo.ResumoFuncionario;

import java.sql.SQLException;
import java.util.List;

public class RelatorioServicosEFuncionariosMaisSolicitados implements Relatorio {
    private final SessaoDAO dao = new SessaoDAO();

    @Override
    public String getTitulo() {
        return "Relatório de serviços e funcionários mais solicitados";
    }

    @Override
    public void gerar() throws SQLException {
        List<ResumoFuncionario> FuncTop3 = dao.listarFuncionariosMaisSolicitados();
        List<String> SvTop3 = dao.listarServicosMaisSolicitados();

        if (FuncTop3.isEmpty()) {
            System.out.println("Nenhum funcionário encontrado.");
        } else {
            System.out.println("\n========== FUNCIONÁRIOS COM MAIS SESSÕES (TOP 3) ==========");
            int posicao = 1;
            for (ResumoFuncionario rf : FuncTop3) {
                System.out.printf("%dº - %s | Total de sessões: %d%n",
                posicao++,
                rf.getFuncionario().getNome(),
                rf.getQntSessoes());
            }
        }

        if (SvTop3.isEmpty()) {
            System.out.println("Nenhum serviço encontrado.");
            return;
        }
        System.out.println("\n========== SERVIÇOS MAIS SOLICITADOS (TOP 3) ==========");
        for (String linha : SvTop3) {
            System.out.println(linha);
        }
    }
}
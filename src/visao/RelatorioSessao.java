package visao;

import dao.SessaoDAO;
import modelo.Sessao;

import java.sql.SQLException;
import java.util.List;

public class RelatorioSessao implements Relatorio {

    private final SessaoDAO dao = new SessaoDAO();

    @Override
    public String getTitulo() {
        return "Relatório de todas as sessões cadastradas";
    }

    @Override
    public void gerar() throws SQLException {

        List<Sessao> sessoes = dao.listarTodos();

        System.out.println("\n============================= RELATÓRIO DE SESSÕES =============================");

        if (sessoes.isEmpty()) {
            System.out.println("Nenhuma sessão cadastrada.");
            return;
        }

        System.out.println("ID | Cliente | Funcionário | Serviço | Data e horário | Valor e forma de pagamento");
        System.out.println("----------------------------------------------------------------------------------");

        for (Sessao s : sessoes) {
            String formaPag = "Em aberto";
            if (s.isPago()) {
                formaPag = s.getPagamento().getForma();
            }
            System.out.printf("%d | %s | %s | %s | %s | R$ %.2f%n - %s",
                    s.getId(),
                    s.getCliente().getNome(),
                    s.getFuncionario().getNome(),
                    s.getServico().getNome(),
                    s.getDataHora(),
                    s.getServico().getValor(),
                    formaPag
            );
        }

        System.out.println("==================================================================================");
        System.out.println("Total de sessões: " + sessoes.size());
    }
}
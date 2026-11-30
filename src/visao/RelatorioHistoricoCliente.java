package visao;

import dao.SessaoDAO;
import modelo.Cliente;
import modelo.Sessao;

import java.sql.SQLException;
import java.util.List;

public class RelatorioHistoricoCliente implements Relatorio {

    private final SessaoDAO dao = new SessaoDAO();

    @Override
    public String getTitulo() {
        return "Histórico de sessões do(a) cliente";
    }

    @Override
    public void gerar() throws SQLException {
        Cliente cliente = Selecao.escolherCliente();
        if (cliente == null) {
            return;
        }
        List<Sessao> sessoes = dao.listarPorCliente(cliente.getId());
        System.out.println("\n~Histórico de " + cliente.getNome() + "~");
        if (sessoes.isEmpty()) {
            System.out.println("Nenhuma sessão registrada.");
            return;
        }

        double total = 0;
        for (Sessao s : sessoes) {
            System.out.println(s);
            total += s.getServico().getValor();
        }
        System.out.println(sessoes.size() + " sessão(ões), total gasto: R$ " + String.format("%.2f", total));
    }
}
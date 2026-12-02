package dao;

import conexao.ConexaoBD;
import modelo.Sessao;
import modelo.Cliente;
import modelo.Funcionario;
import modelo.Pagamento;
import modelo.Servico;
import modelo.Sala;
import modelo.ResumoFuncionario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SessaoDAO implements DAO<Sessao>{
    private FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
    private PagamentoDAO pagamentoDAO = new PagamentoDAO();

    private static final String SELECT_BASE =
        "SELECT s.id_sessao, s.data_sessao, s.horario, s.numero_sala, p.forma," +
        "c.id_cliente, c.nome AS nome_cliente, c.telefone AS telefone_cliente, " +
        "f.id_funcionario, f.nome AS nome_funcionario, " +
        "f.telefone AS telefone_funcionario, f.cargo, " +
        "sv.id_servico, sv.nome_servico, sv.categoria, " +
        "sv.duracao_em_minutos, sv.valor " +
        "FROM sessao s " +
        "INNER JOIN cliente c ON s.id_cliente = c.id_cliente " +
        "INNER JOIN funcionario f ON s.id_funcionario = f.id_funcionario " +
        "LEFT JOIN pagamento p ON s.id_sessao = p.id_sessao " +
        "INNER JOIN servico sv ON s.id_servico = sv.id_servico ";

    @Override
    public boolean inserir(Sessao sessao) throws SQLException {
        int idFunc = sessao.getFuncionario().getId();
        int idServ = sessao.getServico().getId();
        if (!funcionarioDAO.verificarHabilitacao(idFunc, idServ)) {
            throw new SQLException("Operação bloqueada: Este funcionário não está habilitado para realizar este serviço.");
        }

        String sql = "INSERT INTO sessao " +
            "(id_sessao, id_cliente, data_sessao, horario, " +
            "id_funcionario, numero_sala, id_servico) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = ConexaoBD.getConexao();
            PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, sessao.getId());
            stmt.setInt(2, sessao.getCliente().getId());
            stmt.setDate(3, Date.valueOf(sessao.getDataHora().toLocalDate()));
            stmt.setTime(4, Time.valueOf(sessao.getDataHora().toLocalTime()));
            stmt.setInt(5, sessao.getFuncionario().getId());
            stmt.setInt(6, sessao.getSala().getNumero());
            stmt.setInt(7, sessao.getServico().getId());

            boolean sessaoInserida = stmt.executeUpdate() > 0;

            if (sessaoInserida) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        sessao.setId(rs.getInt(1));
                    }
                }
                if (sessao.getPagamento() != null) {
                    sessao.getPagamento().setIdSessao(sessao.getId());
                    pagamentoDAO.inserir(sessao.getId(), sessao.getPagamento().getForma());
                }
            }
            return sessaoInserida;
        }
    }

    @Override
    public List<Sessao> listarTodos() throws SQLException {
        List<Sessao> sessoes = new ArrayList<>();

        String sql = SELECT_BASE +
            "ORDER BY s.id_sessao";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                sessoes.add(montarSessao(rs));
            }
        }

        return sessoes;
    }

    public List<Sessao> listarPorCliente(int id) throws SQLException {
        String sql = SELECT_BASE + " WHERE c.id_cliente = ? ORDER BY s.data_sessao DESC";
        List<Sessao> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarSessao(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public Sessao buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE +
            "WHERE s.id_sessao = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montarSessao(rs);
                }
            }
        }

        return null;
    }

    @Override
    public boolean atualizar(Sessao sessao) throws SQLException {
        int idFunc = sessao.getFuncionario().getId();
        int idServ = sessao.getServico().getId();
        if (!funcionarioDAO.verificarHabilitacao(idFunc, idServ)) {
            throw new SQLException("Operação bloqueada: Este funcionário não está habilitado para realizar este serviço.");
        }

        String sql = "UPDATE sessao SET " +
            "id_cliente = ?, data_sessao = ?, horario = ?, " +
            "id_funcionario = ?, numero_sala = ?, id_servico = ? " +
            "WHERE id_sessao = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, sessao.getCliente().getId());
            stmt.setDate(2, Date.valueOf(sessao.getDataHora().toLocalDate()));
            stmt.setTime(3, Time.valueOf(sessao.getDataHora().toLocalTime()));
            stmt.setInt(4, sessao.getFuncionario().getId());
            stmt.setInt(5, sessao.getSala().getNumero());
            stmt.setInt(6, sessao.getServico().getId());
            stmt.setInt(7, sessao.getId());

            boolean atualizado = stmt.executeUpdate() > 0;

            if (atualizado) {
                if (sessao.getPagamento() == null) {
                    pagamentoDAO.excluir(sessao.getId()); 
                } else if (pagamentoDAO.buscarPorId(sessao.getId()) != null) {
                    pagamentoDAO.atualizar(sessao.getId(), sessao.getPagamento().getForma());
                } else {
                    pagamentoDAO.inserir(sessao.getId(), sessao.getPagamento().getForma());
                }
            }
            return atualizado;
        }
    }

    @Override
    public boolean excluir(int id) throws SQLException {
        pagamentoDAO.excluir(id);

        String sql = "DELETE FROM sessao WHERE id_sessao = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        }
    }

    private Sessao montarSessao(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(rs.getInt("id_cliente"));
        cliente.setNome(rs.getString("nome_cliente"));
        cliente.setTelefone(rs.getString("telefone_cliente"));

        Funcionario funcionario = new Funcionario();
        funcionario.setId(rs.getInt("id_funcionario"));
        funcionario.setNome(rs.getString("nome_funcionario"));
        funcionario.setTelefone(rs.getString("telefone_funcionario"));
        funcionario.setCargo(rs.getString("cargo"));

        Servico servico = new Servico();
        servico.setId(rs.getInt("id_servico"));
        servico.setNome(rs.getString("nome_servico"));
        servico.setCategoria(rs.getString("categoria"));
        servico.setDuracaoMinutos(rs.getInt("duracao_em_minutos"));
        servico.setValor(rs.getDouble("valor"));

        Sala sala = new Sala();
        sala.setNumero(rs.getInt("numero_sala"));

        Sessao sessao = new Sessao();
        sessao.setId(rs.getInt("id_sessao"));
        sessao.setCliente(cliente);
        sessao.setFuncionario(funcionario);
        sessao.setSala(sala);
        sessao.setServico(servico);
        
        LocalDateTime dataHora = LocalDateTime.of(
            rs.getDate("data_sessao").toLocalDate(),
            rs.getTime("horario").toLocalTime()
        );
        sessao.setDataHora(dataHora);

        String formaPagamento = rs.getString("forma");
        if (formaPagamento != null) {
            Pagamento pag = new Pagamento();
            pag.setIdSessao(sessao.getId());
            pag.setForma(formaPagamento);
            sessao.setPagamento(pag);
        }
        
        return sessao;
    }

        public List<ResumoFuncionario> resumoPorFuncionario() throws SQLException {
            String sql = "SELECT " + FuncionarioDAO.COLUNAS + ", "
            + "COUNT(s.id_sessao) AS quantidade, "
            + "COALESCE(SUM(CASE WHEN p.id_sessao IS NOT NULL THEN sv.valor ELSE 0 END), 0) AS total "
            + "FROM funcionario f "
            + "LEFT JOIN sessao s ON s.id_funcionario = f.id_funcionario "
            + "LEFT JOIN servico sv ON sv.id_servico = s.id_servico "
            + "LEFT JOIN pagamento p ON p.id_sessao = s.id_sessao "
            + "GROUP BY f.id_funcionario, f.nome, f.telefone, f.cargo "
            + "ORDER BY total DESC";

            List<ResumoFuncionario> lista = new ArrayList<>();
            try (Connection con = ConexaoBD.getConexao();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ResumoFuncionario(
                        FuncionarioDAO.montarFuncionario(rs),
                        rs.getInt("quantidade"),
                        rs.getDouble("total")));
                }
            }
            return lista;
        }

        public List<ResumoFuncionario> listarFuncionariosMaisSolicitados() throws SQLException {
            String sql = "SELECT " + FuncionarioDAO.COLUNAS + ", "
            + "COUNT(s.id_sessao) AS quantidade, "
            + "COALESCE(SUM(sv.valor), 0) AS total "
            + "FROM funcionario f "
            + "LEFT JOIN sessao s ON s.id_funcionario = f.id_funcionario "
            + "LEFT JOIN servico sv ON sv.id_servico = s.id_servico "
            + "GROUP BY f.id_funcionario, f.nome, f.telefone, f.cargo "
            + "ORDER BY quantidade DESC, total DESC "
            + "LIMIT 3";

            List<ResumoFuncionario> lista = new ArrayList<>();
            try (Connection con = ConexaoBD.getConexao();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ResumoFuncionario(
                    FuncionarioDAO.montarFuncionario(rs),
                    rs.getInt("quantidade"),
                    rs.getDouble("total")));
                }
            }
            return lista;
        }

        public List<String> listarServicosMaisSolicitados() throws SQLException {
            String sql = "SELECT sv.nome_servico, "
            + "COUNT(s.id_sessao) AS quantidade "
            + "FROM servico sv "
            + "LEFT JOIN sessao s ON s.id_servico = sv.id_servico "
            + "GROUP BY sv.id_servico, sv.nome_servico "
            + "ORDER BY quantidade DESC "
            + "LIMIT 3";

            List<String> lista = new ArrayList<>();
            try (Connection con = ConexaoBD.getConexao();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                int pos = 1;
                while (rs.next()) {
                    lista.add(pos++ + "º - " + rs.getString("nome_servico") + " | Total de sessões: " + rs.getInt("quantidade"));
                }
            }
            return lista;
        }
}

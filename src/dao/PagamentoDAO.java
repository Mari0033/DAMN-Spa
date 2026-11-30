package dao;

import conexao.ConexaoBD;
import modelo.Pagamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PagamentoDAO {

    public boolean inserir(int idSessao, String forma) throws SQLException {

        String sql = "INSERT INTO pagamento (id_sessao, forma) VALUES (?, ?)";

        try (Connection conexao = ConexaoBD.getConexao();
            PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idSessao);
            stmt.setString(2, forma);

            return stmt.executeUpdate() > 0;
        }
    }

    public List<Pagamento> listarTodos() throws SQLException {

        List<Pagamento> pagamentos = new ArrayList<>();

        String sql = "SELECT id_sessao, forma FROM pagamento ORDER BY id_sessao";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                pagamentos.add(montarPagamento(rs));
            }
        }

        return pagamentos;
    }

    public Pagamento buscarPorId(int idSessao) throws SQLException {

        String sql = "SELECT id_sessao, forma FROM pagamento WHERE id_sessao = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idSessao);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montarPagamento(rs);
                }
            }
        }

        return null;
    }

    public boolean atualizar(int idSessao, String forma) throws SQLException {

        String sql = "UPDATE pagamento SET forma = ? WHERE id_sessao = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, forma);
            stmt.setInt(2, idSessao);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int idSessao) throws SQLException {

        String sql = "DELETE FROM pagamento WHERE id_sessao = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idSessao);

            return stmt.executeUpdate() > 0;
        }
    }

    private Pagamento montarPagamento(ResultSet rs) throws SQLException {

        Pagamento pagamento = new Pagamento();
        pagamento.setIdSessao(rs.getInt("id_sessao"));
        pagamento.setForma(rs.getString("forma"));

        return pagamento;
    }
}
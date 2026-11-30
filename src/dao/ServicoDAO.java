package dao;

import conexao.ConexaoBD;
import modelo.Servico;
import modelo.Funcionario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServicoDAO {
    private FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

    static final String COLUNAS = "s.id_servico, s.nome_servico, "
            + "s.categoria, s.duracao_em_minutos, s.valor";

    private static final String SELECT_BASE = "SELECT " + COLUNAS + " FROM servico s";

    public void inserir(Servico servico) throws SQLException {
        String sql = "INSERT INTO servico (nome_servico, categoria, duracao_em_minutos, valor) VALUES (?, ?, ?, ?)";
       try (Connection con = ConexaoBD.getConexao();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
           ps.setString(1, servico.getNome());
            ps.setString(2, servico.getCategoria());
            ps.setInt(3, servico.getDuracaoMinutos());
            ps.setDouble(4, servico.getValor());

            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    servico.setId(rs.getInt(1));
                }
            }
            if (servico.getFuncionarios() != null) {
                for (Funcionario f : servico.getFuncionarios()) {
                    funcionarioDAO.adicionarHabilitacao(f.getId(), servico.getId());
                }
            }
        }
    }
    

    public List<Servico> listarTodos() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY s.id_servico";
        List<Servico> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarServico(rs));
            }
        }
        
        return lista;
    }

    public Servico buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + " WHERE s.id_servico = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarServico(rs);
                }
            }
        }
        return null;
    }

    public boolean atualizar(Servico servico) throws SQLException {
        String sql = "UPDATE servico SET nome_servico = ?, categoria = ?,  duracao_em_minutos = ?, valor = ? WHERE id_servico = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, servico.getNome());
            ps.setString(2, servico.getCategoria());
            ps.setInt(3, servico.getDuracaoMinutos());
            ps.setDouble(4, servico.getValor());
            ps.setInt(5, servico.getId());
            
            boolean atualizado = ps.executeUpdate() > 0;
            if (atualizado && servico.getFuncionarios() != null) {
                removerTodasHabilitacoesDoServico(servico.getId());
                for (Funcionario f : servico.getFuncionarios()) {
                    funcionarioDAO.adicionarHabilitacao(f.getId(), servico.getId());
                }
            }
            return atualizado;

            }
    }

    public boolean excluir(int id) throws SQLException {
        removerTodasHabilitacoesDoServico(id);

        String sql = "DELETE FROM servico WHERE id_servico = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    static Servico montarServico(ResultSet rs) throws SQLException {
        Servico servico = new Servico();
        servico.setId(rs.getInt("id_servico"));
        servico.setNome(rs.getString("nome_servico"));
        servico.setCategoria(rs.getString("categoria"));
        servico.setDuracaoMinutos(rs.getInt("duracao_em_minutos"));
        servico.setValor(rs.getDouble("valor"));
        servico.setFuncionarios(buscarFuncionariosPorServico(servico.getId()));

        return servico;
    }

        public static ArrayList<Funcionario> buscarFuncionariosPorServico(int idServico) throws SQLException {
        ArrayList<Funcionario> listaFuncionarios = new ArrayList<>();
    
        String sql = "SELECT f.* " +
                   "FROM funcionario f " +
                   "INNER JOIN habilitacao_servico hs ON f.id_funcionario = hs.id_funcionario " +
                   "WHERE hs.id_servico = ?";

        try (Connection conexao = ConexaoBD.getConexao();
        PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, idServico);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Funcionario f = new Funcionario();
                
                    f.setId(rs.getInt("id_funcionario"));
                    f.setNome(rs.getString("nome"));
                    f.setTelefone(rs.getString("telefone"));
                    f.setCargo(rs.getString("cargo"));
                
                    listaFuncionarios.add(f);
                }
            }
        }   
    
        return listaFuncionarios;
    }

        public boolean removerTodasHabilitacoesDoServico(int idServico) throws SQLException {
        String sql = "DELETE FROM habilitacao_servico WHERE id_servico = ?";

            try (Connection conexao = ConexaoBD.getConexao();
            PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, idServico);

            return ps.executeUpdate() > 0;
            }
    }
}
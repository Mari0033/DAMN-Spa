package dao;

import conexao.ConexaoBD;
import modelo.Funcionario;
import modelo.Servico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

 static final String COLUNAS = "f.id_funcionario AS id_funcionario, f.nome AS nome, "
            + "f.telefone AS telefone, f.cargo";

             private static final String SELECT_BASE = "SELECT " + COLUNAS + " FROM funcionario f";

    public void inserir(Funcionario func) throws SQLException {
        String sql = "INSERT INTO funcionario (nome, telefone, cargo) VALUES (?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, func.getNome());
            ps.setString(2, func.getTelefone());
            ps.setString(3, func.getCargo());
            ps.executeUpdate();
        
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    func.setId(rs.getInt(1));
                }
            }

            if (func.getServicos() != null) {
                for (Servico s : func.getServicos()) {
                    adicionarHabilitacao(func.getId(), s.getId());
                }
            }
        }
    }
            
    public List<Funcionario> listarTodos() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY f.nome";
        List<Funcionario> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarFuncionario(rs));
            }
        }
        return lista;
    }

    public Funcionario buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + " WHERE f.id_funcionario = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarFuncionario(rs);
                }
            }
        }
        return null;
    }

    public boolean atualizar(Funcionario func) throws SQLException {
        String sql = "UPDATE funcionario SET nome = ?, telefone = ?, cargo = ?  WHERE id_funcionario = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, func.getNome());
            ps.setString(2, func.getTelefone());
            ps.setString(3, func.getCargo());
            ps.setInt(4, func.getId());

            boolean atualizado = ps.executeUpdate() > 0;

            if (atualizado && func.getServicos() != null) {
                removerTodasHabilitacoesDoFuncionario(func.getId());
                for (Servico s : func.getServicos()) {
                    adicionarHabilitacao(func.getId(), s.getId());
                }
            }
            return atualizado;
        }
    }

    public boolean excluir(int id) throws SQLException {
        removerTodasHabilitacoesDoFuncionario(id);

        String sql = "DELETE FROM funcionario WHERE id_funcionario = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    static Funcionario montarFuncionario(ResultSet rs) throws SQLException {
        Funcionario func = new Funcionario();
        func.setId(rs.getInt("id_funcionario"));
        func.setNome(rs.getString("nome"));
        func.setTelefone(rs.getString("telefone"));
        func.setCargo(rs.getString("cargo"));
        func.setServicos(buscarServicosPorFuncionario(func.getId()));

        return func;
    }

    public boolean adicionarHabilitacao(int idFuncionario, int idServico) throws SQLException {
        String sql = "INSERT INTO habilitacao_servico (id_funcionario, id_servico) VALUES (?, ?)";

            try (Connection conexao = ConexaoBD.getConexao();
            PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, idFuncionario);
            ps.setInt(2, idServico); 

            return ps.executeUpdate() > 0;
            }
    }

    public boolean removerHabilitacao(int idFuncionario, int idServico) throws SQLException {
        String sql = "DELETE FROM habilitacao_servico WHERE id_funcionario = ? AND id_servico = ?";

            try (Connection conexao = ConexaoBD.getConexao();
            PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, idFuncionario);
            ps.setInt(2, idServico); 

            return ps.executeUpdate() > 0;
            }
    }

    public boolean removerTodasHabilitacoesDoFuncionario(int idFuncionario) throws SQLException {
        String sql = "DELETE FROM habilitacao_servico WHERE id_funcionario = ?";

            try (Connection conexao = ConexaoBD.getConexao();
            PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, idFuncionario);

            return ps.executeUpdate() > 0;
            }
    }

    public static ArrayList<Servico> buscarServicosPorFuncionario(int idFuncionario) throws SQLException {
        ArrayList<Servico> listaServicos = new ArrayList<>();
    
        String sql = "SELECT s.* " +
                   "FROM servico s " +
                   "INNER JOIN habilitacao_servico hs ON s.id_servico = hs.id_servico " +
                   "WHERE hs.id_funcionario = ?";

        try (Connection conexao = ConexaoBD.getConexao();
        PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, idFuncionario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Servico s = new Servico();
                
                    s.setId(rs.getInt("id_servico"));
                    s.setNome(rs.getString("nome_servico"));
                    s.setCategoria(rs.getString("categoria"));
                    s.setValor(rs.getDouble("valor"));
                    s.setDuracaoMinutos(rs.getInt("duracao_em_minutos"));
                
                    listaServicos.add(s);
                }
            }
        }   
    
        return listaServicos;
    }

        public boolean verificarHabilitacao(int idFuncionario, int idServico) throws SQLException {
        String sql = "SELECT 1 FROM habilitacao_servico WHERE id_funcionario = ? AND id_servico = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, idFuncionario);
            ps.setInt(2, idServico);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
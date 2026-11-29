package dao;

import conexao.ConexaoBD;
import modelo.Sala;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalaDAO {

    public boolean inserir(Sala sala) throws SQLException {

        String sql = "INSERT INTO sala (numero_sala) VALUES (?)";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, sala.getNumero());

            return stmt.executeUpdate() > 0;
        }
    }

    public List<Sala> listarTodos() throws SQLException {

        List<Sala> salas = new ArrayList<>();

        String sql = "SELECT numero_sala FROM sala ORDER BY numero_sala";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                salas.add(montarSala(rs));
            }
        }

        return salas;
    }

    public Sala buscarPorId(int numero) throws SQLException {

        String sql = "SELECT numero_sala FROM sala WHERE numero_sala = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, numero);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montarSala(rs);
                }
            }
        }

        return null;
    }

    public boolean atualizar(int numeroAntigo, Sala sala) throws SQLException {

        String sql = "UPDATE sala SET numero_sala = ? WHERE numero_sala = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, sala.getNumero());
            stmt.setInt(2, numeroAntigo);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int numero) throws SQLException {

        String sql = "DELETE FROM sala WHERE numero_sala = ?";

        try (Connection conexao = ConexaoBD.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, numero);

            return stmt.executeUpdate() > 0;
        }
    }

    private Sala montarSala(ResultSet rs) throws SQLException {

        Sala sala = new Sala();
        sala.setNumero(rs.getInt("numero_sala"));

        return sala;
    }
}
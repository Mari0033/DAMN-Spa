package dao;

import java.sql.SQLException;
import java.util.List;

public interface DAO<T> {
    boolean inserir(T entidade) throws SQLException;
    List<T> listarTodos() throws SQLException;
    T buscarPorId(int id) throws SQLException;
    boolean atualizar(T entidade) throws SQLException;
    boolean excluir(int id) throws SQLException;
}
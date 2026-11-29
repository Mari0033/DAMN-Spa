package visao;

import java.sql.SQLException;

public interface Relatorio {
    String getTitulo();

    void gerar() throws SQLException;
}


import conexao.ConexaoBD;
import visao.MenuPrincipal;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {

        try (Connection con = ConexaoBD.getConexao()) {
            System.out.println("Conectado ao banco damn_spa");
        } catch (SQLException e) {
            System.out.println("Não foi possível conectar ao MySQL: " + e.getMessage());
            System.out.println("Confira se o MySQL está rodando, se o script foi executado "
                    + "e se o usuário e a senha em ConexaoBD estão certos.");
            return;
        }

        new MenuPrincipal().executar();
        System.out.println("Até logo!");
    }
}

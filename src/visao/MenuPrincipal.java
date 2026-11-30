package visao;

public class MenuPrincipal extends MenuBase {

    // Vetor com todos os menus disponíveis no sistema.
    private final MenuBase[] menus = {
        new MenuCliente(),
        new MenuSala(),
        new MenuFuncionario(),
        new MenuServico(),
        new MenuSessao(),
        new MenuPagamento(),
        new MenuRelatorios()
    };

    @Override
    protected String titulo() {
        return "DAMN-Spa";
    }

    @Override
    protected String textoSair() {
        return "Sair";
    }

    @Override
    protected void mostrarOpcoes() {
        for (int i = 0; i < menus.length; i++) {
            System.out.println((i + 1) + " - " + menus[i].titulo());
        }
    }

    @Override
    protected void tratarOpcao(int opcao) {
        if (opcao >= 1 && opcao <= menus.length) {
            menus[opcao - 1].executar();
        } else {
            System.out.println("Opção inválida.");
        }
    }
}
package modelo;

import java.util.Set;

public class Pagamento {
    private int idSessao;
    private String forma;

    public Pagamento() {}

    public Pagamento(int idSessao, String forma) {
        this.idSessao = idSessao;
        setForma(forma);
    }

    public Pagamento(String forma) {
        setForma(forma);
    }

    public int getIdSessao() {
        return idSessao;
    }

    public void setIdSessao(int idSessao) {
        this.idSessao = idSessao;
    }

    public String getForma() {
        return forma;
    }

    public void setForma(String forma) {
        Set<String> formasPermitidas = Set.of("Crédito", "Débito", "Pix", "Dinheiro");
    
        if (formasPermitidas.contains(forma)) {
            this.forma = forma;
        }
    }

    public String toString() {
        return "Sessão: #" + idSessao + " | Forma: " + forma;
    }
}
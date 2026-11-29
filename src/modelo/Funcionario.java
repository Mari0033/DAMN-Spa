package modelo;

import java.util.ArrayList;

public class Funcionario extends Pessoa{
    private String cargo;
    private ArrayList<Servico> servicos;

    public Funcionario() {
    }

    public Funcionario(int id, String nome, String telefone, String cargo) {
        super(id, nome, telefone);
        this.cargo = cargo;
        this.servicos = new ArrayList<>();
    }

    @Override
    public String getTipo() {
        return "Funcionário";
    }

    @Override
    protected String detalhes() {
        String texto = "";
        if (cargo != null) {
            texto += " | " + cargo;
        }

        texto += " | Habilitação para: ";
        String nomes = "";
        for (Servico s : servicos) {
            nomes += s.getNome() + ", ";
        }

        if (nomes.isEmpty()) {
            nomes = "nenhum serviço";
        } else {
            nomes = nomes.substring(0, nomes.length() - 2);
        }

        texto += nomes;

        return texto;
    }

    public String getCargo() {
        return cargo;
    }
    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public ArrayList<Servico> getServicos() {
        return servicos;
    }

    public void setServicos(ArrayList<Servico> servicos) {
        this.servicos = servicos;
    }
}

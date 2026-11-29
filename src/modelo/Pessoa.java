package modelo;

public abstract class Pessoa {

    protected int id;
    protected String nome;
    protected String telefone;

    public Pessoa() {
    }

    public Pessoa(int id, String nome, String telefone) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
    }

    public abstract String getTipo();

    protected abstract String detalhes();

    @Override
    public String toString() {
        return getTipo() + " #" + id + " - " + nome + " | tel.: " + telefone + detalhes();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
}

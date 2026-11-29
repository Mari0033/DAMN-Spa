package modelo;

import java.util.ArrayList;

public class Servico {
    private int id;
    private String nome;
    private String categoria;
    private int duracaoMinutos;
    private double valor;
    private ArrayList<Funcionario> funcionarios;

    public Servico() {}

    public Servico(int id, String nome, String categoria, int duracaoMinutos, double valor) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.funcionarios = new ArrayList<>();
        setDuracaoMinutos(duracaoMinutos);
        setValor(valor);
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

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        if (duracaoMinutos <= 0 || duracaoMinutos > 90) {
            throw new IllegalArgumentException("A duração não pode ser negativa ou nula e tem limite de 1h30");
        }
        this.duracaoMinutos = duracaoMinutos;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("O preço não pode ser negativo");
        }
        this.valor = valor;
    }

    public ArrayList<Funcionario> getFuncionarios() {
        return funcionarios;
    }

    public void setFuncionarios(ArrayList<Funcionario> funcionarios) {
        this.funcionarios = funcionarios;
    }

    @Override
    public String toString() {
    String nomes = "";

    for (Funcionario f : funcionarios) {
        nomes += f.getNome() + ", ";
    }

    if (nomes.isEmpty()) {
        nomes = "Nenhum";
    } else {
        nomes = nomes.substring(0, nomes.length() - 2);
    }

    return " #" + id + " - " + nome + " | " + categoria
        + " | Funcionários habilitados: " + nomes
        + " | " + duracaoMinutos + " minutos | R$ " + valor;
}
}

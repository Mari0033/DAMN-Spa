package modelo;

public class ResumoFuncionario {
    private Funcionario funcionario;
    private int qntSessoes;
    private double totalFaturado;

    public ResumoFuncionario() {
    }

    public ResumoFuncionario(Funcionario funcionario, int qntSessoes, double totalFaturado) {
        this.funcionario = funcionario;
        this.qntSessoes = qntSessoes;
        this.totalFaturado = totalFaturado;
    }

    @Override
    public String toString() {
        return String.format("%-22s | %3d sessão/sessões | R$ %9.2f",
                funcionario.getNome(), qntSessoes, totalFaturado);
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public int getQntSessoes() {
        return qntSessoes;
    }

    public void setQntSessoes(int qntSessoes) {
        this.qntSessoes = qntSessoes;
    }

    public double getTotalFaturado() {
        return totalFaturado;
    }

    public void setTotalFaturado(double totalFaturado) {
        this.totalFaturado = totalFaturado;
    }
}

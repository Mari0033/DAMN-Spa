package modelo;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

public class Sessao {
    public static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    

    private int id;
    private Cliente cliente;
    private Funcionario funcionario;
    private Sala sala;
    private Servico servico;
    private LocalDateTime dataHora;
    private Pagamento pagamento;

    public Sessao() {}

    public Sessao(Cliente cliente, Funcionario funcionario, Servico servico, Sala sala, LocalDateTime dataHora) {
        this.cliente = cliente;
        this.funcionario = funcionario;
        this.sala = sala;
        this.pagamento = null;
        this.servico = servico;
        setDataHora(dataHora);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        if (!horarioValido(dataHora)) {
            throw new IllegalArgumentException("Hora inválida! Os horários permitidos são: 07:00, 08:30, 10:00, 11:30, 13:00, 14:30, 16:00, 17:30, 19:00 e 20:30.");
        }
        this.dataHora = dataHora;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

    public String toString() {
        String sessao = "#" + id + " - " + dataHora.format(FORMATO_DATA_HORA) 
        + " | " + servico.getNome() + " (" + servico.getCategoria() + ")"
        + " | Cliente: " + cliente.getNome() 
        + " | Profissional: " + funcionario.getNome() 
        + " | Sala: " + sala.getNumero()
        + " | R$ " + String.format("%.2f", servico.getValor()) + ", Forma: ";
        
        if (!isPago()) {
            sessao += "Em aberto";
        } else {
            sessao += pagamento.getForma();
        }
        return sessao;
    }

    public boolean isPago() {
        return this.pagamento != null;
    }

    public static boolean horarioValido(LocalDateTime dataHora) {
        if (dataHora == null) {
            return false;
        }
        Set<LocalTime> horariosPermitidos = Set.of(
            LocalTime.of(7, 0), LocalTime.of(8, 30), LocalTime.of(10, 0),
            LocalTime.of(11, 30), LocalTime.of(13, 0), LocalTime.of(14, 30),
            LocalTime.of(16, 0), LocalTime.of(17, 30), LocalTime.of(19, 0), LocalTime.of(20, 30)
        );
        return horariosPermitidos.contains(dataHora.toLocalTime());
    }
}

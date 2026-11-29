package visao;

import dao.ClienteDAO;
import dao.FuncionarioDAO;
import dao.ServicoDAO;
import dao.SalaDAO;
import dao.SessaoDAO;

import modelo.Cliente;
import modelo.Funcionario;
import modelo.Servico;
import modelo.Sala;
import modelo.Sessao;

import java.sql.SQLException;
import java.util.List;

public class Selecao {

    public static Cliente escolherCliente() throws SQLException {
        ClienteDAO dao = new ClienteDAO();
        List<Cliente> clientes = dao.listarTodos();
        if (clientes.isEmpty()) {
            System.out.println("Não há clientes cadastrados. Cadastre um cliente primeiro.");
            return null;
        }
        System.out.println("--- Clientes ---");
        for (Cliente c : clientes) {
            System.out.println(c);
        }
        int id = Entrada.lerInteiro("Id do cliente: ");
        Cliente cliente = dao.buscarPorId(id);
        if (cliente == null) {
            System.out.println("Não existe cliente com o id " + id + ".");
        }
        return cliente;
    }

    public static Funcionario escolherFuncionario() throws SQLException {
        FuncionarioDAO dao = new FuncionarioDAO();
        List<Funcionario> funcionarios = dao.listarTodos();
        if (funcionarios.isEmpty()) {
            System.out.println("Não há funcionários cadastrados. Cadastre um funcionário primeiro.");
            return null;
        }
        System.out.println("--- Funcionários ---");
        for (Funcionario f : funcionarios) {
            System.out.println(f);
        }
        int id = Entrada.lerInteiro("Id do funcionário: ");
        Funcionario func = dao.buscarPorId(id);
        if (func == null) {
            System.out.println("Não existe funcionário com o id " + id + ".");
        }
        return func;
    }

        public static Servico escolherServico() throws SQLException {
        ServicoDAO dao = new ServicoDAO();
        List<Servico> servicos = dao.listarTodos();
        if (servicos.isEmpty()) {
            System.out.println("Não há serviços cadastrados. Cadastre um serviço primeiro.");
            return null;
        }
        System.out.println("--- Serviços ---");
        for (Servico s : servicos) {
            System.out.println(s);
        }
        int id = Entrada.lerInteiro("Id do serviço: ");
        Servico sv = dao.buscarPorId(id);
        if (sv == null) {
            System.out.println("Não existe serviço com o id " + id + ".");
        }
        return sv;
    }

    public static Sala escolherSala() throws SQLException {
        SalaDAO dao = new SalaDAO();
        List<Sala> salas = dao.listarTodos();
        if (salas.isEmpty()) {
            System.out.println("Não há salas cadastradas. Cadastre uma sala primeiro.");
            return null;
        }
        System.out.println("--- Salas ---");
        for (Sala s : salas) {
            System.out.println(s);
        }
        int id = Entrada.lerInteiro("Número da sala: ");
        Sala sala = dao.buscarPorId(id);
        if (sala == null) {
            System.out.println("Não existe sala com o número " + id + ".");
        }
        return sala;
    }

    public static Sessao escolherSessao() throws SQLException {
        SessaoDAO dao = new SessaoDAO();
        List<Sessao> sessoes = dao.listarTodos();
        if (sessoes.isEmpty()) {
            System.out.println("Não há sessões cadastradas. Cadastre uma sessão primeiro.");
            return null;
        }
        System.out.println("--- Sessões ---");
        for (Sessao s : sessoes) {
            System.out.println(s);
        }
        int id = Entrada.lerInteiro("Id da sessão: ");
        Sessao sessao = dao.buscarPorId(id);
        if (sessao == null) {
            System.out.println("Não existe sessao com o id " + id + ".");
        }
        return sessao;
    }
}

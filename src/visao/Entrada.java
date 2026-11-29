package visao;

import modelo.Sessao;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Entrada {
    private static final Scanner TECLADO = new Scanner(System.in);

    public static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(TECLADO.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    public static double lerDouble(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            double valor = converterDouble(TECLADO.nextLine().trim());
            if (valor > 0) {
                return valor;
            }
        }
    }

    public static String lerTextoObrigatorio(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = TECLADO.nextLine().trim();
            if (!linha.isEmpty()) {
                return linha;
            }
            System.out.println("Este campo é obrigatório.");
        }
    }

    public static String lerTextoOpcional(String mensagem) {
        System.out.print(mensagem);
        String linha = TECLADO.nextLine().trim();
        if (linha.isEmpty()) {
            return null;
        }
        return linha;
    }

    public static LocalDateTime lerDataHora(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            LocalDateTime data = converterDataHora(TECLADO.nextLine().trim());
            if (data != null) {
                return data;
            }
        }
    }

    public static boolean confirmar(String pergunta) {
        while (true) {
            System.out.print(pergunta + " (S/N): ");
            String resposta = TECLADO.nextLine().trim().toUpperCase();
            if (resposta.equals("S")) {
                return true;
            }
            if (resposta.equals("N")) {
                return false;
            }
            System.out.println("Responda S ou N.");
        }
    }

    public static String lerTextoOuManter(String campo, String atual) {
        System.out.print(campo + " [" + atual + "]: ");
        String linha = TECLADO.nextLine().trim();
        if (linha.isEmpty()) {
            return atual;
        }
        return linha;
    }

    public static String lerTextoOpcionalOuManter(String campo, String atual) {
        String mostrar = (atual == null) ? "" : atual;
        System.out.print(campo + " [" + mostrar + "] (- apaga): ");
        String linha = TECLADO.nextLine().trim();
        if (linha.isEmpty()) {
            return atual;
        }
        if (linha.equals("-")) {
            return null;
        }
        return linha;
    }

            public static int lerInteiroOuManter(String campo, int atual) {
        while (true) {
            System.out.print(campo + " [" + atual + "]: ");
            String linha = TECLADO.nextLine().trim();
            if (linha.isEmpty()) {
                return atual;
            }
            int valor = converterInteiro(linha);
            if (valor > 0) {
                return valor;
            }
        }
    }

    public static double lerDoubleOuManter(String campo, double atual) {
        while (true) {
            System.out.print(campo + " [" + String.format("%.2f", atual) + "]: ");
            String linha = TECLADO.nextLine().trim();
            if (linha.isEmpty()) {
                return atual;
            }
            double valor = converterDouble(linha);
            if (valor > 0) {
                return valor;
            }
        }
    }

    public static LocalDateTime lerDataHoraOuManter(String campo, LocalDateTime atual) {
        while (true) {
            System.out.print(campo + " [" + atual.format(Sessao.FORMATO_DATA_HORA) + "]: ");
            String linha = TECLADO.nextLine().trim();
            if (linha.isEmpty()) {
                return atual;
            }
            LocalDateTime data = converterDataHora(linha);
            if (data != null) {
                return data;
            }
        }
    }

        private static int converterInteiro(String texto) {
        try {
            int valor = Integer.parseInt((texto.trim()));
            if (valor > 0) {
                return valor;
            }
            System.out.println("Digite um valor maior que zero:");
        } catch (NumberFormatException e) {
            System.out.println("Digite um número inteiro (ex.: 10):");
        }
        return -1;
    }

    private static double converterDouble(String texto) {
        try {
            double valor = Double.parseDouble(texto.replace(",", "."));
            if (valor > 0) {
                return valor;
            }
            System.out.println("Digite um valor maior que zero:");
        } catch (NumberFormatException e) {
            System.out.println("Digite um número (ex.: 12,5):");
        }
        return -1;
    }

    private static LocalDateTime converterDataHora(String texto) {
        try {
            return LocalDateTime.parse(texto, Sessao.FORMATO_DATA_HORA);
        } catch (DateTimeParseException e) {
            System.out.println("Data inválida. Use o formato dd/mm/aaaa hh:mm (ex.: 25/11/2026 14:30).");
            return null;
        }
    }
}

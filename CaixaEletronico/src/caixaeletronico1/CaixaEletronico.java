package caixaeletronico1;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe CaixaEletronico - implementa o contrato ICaixaEletronico.
 *
 * Gerencia as cedulas disponiveis em uma matriz 6x2:
 *   coluna 0 = valor da cedula
 *   coluna 1 = quantidade disponivel
 *
 * Regras:
 *  - Saque com as maiores notas possiveis (greedy)
 *  - Maximo de 30 cedulas por saque
 *  - Se saldo ficar abaixo da cota minima, caixa para de operar
 *  - Extrato completo exibido ao sair
 */
public class CaixaEletronico implements ICaixaEletronico {

    // ------------------------------------------------------------------ //
    //  MATRIZ DE CEDULAS  [valor | quantidade]                            //
    //  Inicializada conforme tabela do enunciado                          //
    // ------------------------------------------------------------------ //
    private int[][] cedulas = {
        {100, 100},
        { 50, 200},
        { 20, 300},
        { 10, 350},
        {  5, 450},
        {  2, 500}
    };

    /** Cota minima de valor total para o caixa continuar operando (0 = sem limite). */
    private int cotaMinima = 0;

    /** Limite maximo de cedulas por saque. */
    private static final int MAX_CEDULAS_SAQUE = 30;

    /** Historico de operacoes para o extrato final. */
    private List<String> extrato = new ArrayList<>();

    // ================================================================== //
    //  METODOS DA INTERFACE                                               //
    // ================================================================== //

    /**
     * Retorna o valor total em reais disponivel no caixa.
     */
    @Override
    public String pegaValorTotalDisponivel() {
        int total = calcularTotal();
        return "Valor total disponivel no caixa: R$ " + total + ",00";
    }

    /**
     * Efetua o saque solicitado pelo cliente.
     * Prioriza as cedulas de maior valor e limita a 30 cedulas por operacao.
     */
    @Override
    public String sacar(Integer valor) {

        // Verifica cota minima ANTES do saque
        if (cotaMinima > 0 && calcularTotal() <= cotaMinima) {
            return "Caixa Vazio: Chame o Operador";
        }

        if (valor == null || valor <= 0) {
            return "Valor invalido para saque.";
        }

        // Tenta montar o saque usando copia temporaria das quantidades
        int[] quantidadeTemp = new int[cedulas.length];
        for (int i = 0; i < cedulas.length; i++) {
            quantidadeTemp[i] = cedulas[i][1];
        }

        int restante = valor;
        int[] cedulasUsadas = new int[cedulas.length];
        int totalCedulasUsadas = 0;

        for (int i = 0; i < cedulas.length; i++) {
            if (restante == 0) break;

            int valorCedula = cedulas[i][0];
            int qtdDisponivel = quantidadeTemp[i];

            // Quantas cedulas desse valor sao necessarias?
            int qtdNecessaria = restante / valorCedula;
            int qtdUsar = Math.min(qtdNecessaria, qtdDisponivel);

            // Respeita limite de 30 cedulas no total
            int espacoRestante = MAX_CEDULAS_SAQUE - totalCedulasUsadas;
            qtdUsar = Math.min(qtdUsar, espacoRestante);

            cedulasUsadas[i] = qtdUsar;
            totalCedulasUsadas += qtdUsar;
            restante -= qtdUsar * valorCedula;
        }

        // Verifica se o saque foi satisfeito completamente
        if (restante != 0) {
            if (totalCedulasUsadas >= MAX_CEDULAS_SAQUE) {
                return "Saque nao realizado: limite de " + MAX_CEDULAS_SAQUE
                        + " cedulas por operacao seria excedido.";
            }
            return "Saque nao realizado por falta de cedulas.";
        }

        // Confirma o saque: atualiza a matriz real
        StringBuilder sb = new StringBuilder();
        sb.append("=== COMPROVANTE DE SAQUE ===\n");
        sb.append("Valor sacado: R$ ").append(valor).append(",00\n");
        sb.append("Cedulas dispensadas:\n");

        for (int i = 0; i < cedulas.length; i++) {
            if (cedulasUsadas[i] > 0) {
                cedulas[i][1] -= cedulasUsadas[i];
                sb.append("  Nota de R$ ").append(cedulas[i][0])
                  .append(",00 → ").append(cedulasUsadas[i]).append(" cedula(s)\n");
            }
        }

        sb.append("Total de cedulas dispensadas: ").append(totalCedulasUsadas).append("\n");
        sb.append("Saldo atual no caixa: R$ ").append(calcularTotal()).append(",00");

        String resultado = sb.toString();

        // Registra no extrato
        extrato.add("[SAQUE] R$ " + valor + ",00 | Saldo restante: R$ " + calcularTotal() + ",00");

        // Verifica cota minima APOS o saque
        if (cotaMinima > 0 && calcularTotal() <= cotaMinima) {
            resultado += "\n\n⚠ ATENCAO: Caixa Vazio - Chame o Operador";
        }

        return resultado;
    }

    /**
     * Retorna o relatorio com a quantidade de cada cedula disponivel no caixa.
     */
    @Override
    public String pegaRelatorioCedulas() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATORIO DE CEDULAS ===\n");
        sb.append(String.format("%-15s %-15s%n", "Valor (R$)", "Quantidade"));
        sb.append("-------------------------------\n");

        for (int[] cedula : cedulas) {
            sb.append(String.format("R$ %-12d %-15d%n", cedula[0], cedula[1]));
        }

        sb.append("-------------------------------\n");
        sb.append("Total em caixa: R$ ").append(calcularTotal()).append(",00");
        return sb.toString();
    }

    /**
     * Efetua a reposicao de cedulas de um determinado valor.
     */
    @Override
    public String reposicaoCedulas(Integer cedula, Integer quantidade) {
        if (cedula == null || quantidade == null || quantidade <= 0) {
            return "Cedula ou quantidade invalida para reposicao.";
        }

        for (int[] c : cedulas) {
            if (c[0] == cedula) {
                c[1] += quantidade;
                String msg = "Reposicao realizada com sucesso!\n"
                           + "Cedula de R$ " + cedula + ",00: agora com "
                           + c[1] + " unidade(s).\n"
                           + "Saldo total: R$ " + calcularTotal() + ",00";
                extrato.add("[REPOSICAO] " + quantidade + "x R$ " + cedula
                            + ",00 | Saldo: R$ " + calcularTotal() + ",00");
                return msg;
            }
        }

        return "Cedula de R$ " + cedula + ",00 nao reconhecida pelo caixa.\n"
             + "Valores aceitos: 2, 5, 10, 20, 50 e 100.";
    }

    /**
     * Define a cota minima de operacao do caixa.
     * Quando o saldo ficar igual ou abaixo deste valor, o caixa encerra o atendimento.
     */
    @Override
    public String armazenaCotaMinima(Integer minimo) {
        if (minimo == null || minimo < 0) {
            return "Valor invalido para cota minima.";
        }
        this.cotaMinima = minimo;
        String msg = "Cota minima definida com sucesso: R$ " + minimo + ",00\n"
                   + "O caixa encerrara o atendimento caso o saldo fique abaixo deste valor.";
        extrato.add("[COTA MINIMA] Definida em R$ " + minimo + ",00");
        return msg;
    }

    // ================================================================== //
    //  METODOS AUXILIARES                                                 //
    // ================================================================== //

    /**
     * Calcula o valor total disponivel somando (valor x quantidade) de cada cedula.
     */
    private int calcularTotal() {
        int total = 0;
        for (int[] c : cedulas) {
            total += c[0] * c[1];
        }
        return total;
    }

    /**
     * Retorna o extrato completo de todas as operacoes realizadas.
     * Chamado pela GUI ao pressionar o botao Sair.
     */
    public String getExtrato() {
        if (extrato.isEmpty()) {
            return "Nenhuma operacao registrada nesta sessao.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("==============================\n");
        sb.append("     EXTRATO DA SESSAO        \n");
        sb.append("==============================\n");
        for (int i = 0; i < extrato.size(); i++) {
            sb.append((i + 1)).append(". ").append(extrato.get(i)).append("\n");
        }
        sb.append("==============================\n");
        sb.append("Saldo final: R$ ").append(calcularTotal()).append(",00");
        return sb.toString();
    }

    // ================================================================== //
    //  METODO MAIN + GUI                                                  //
    // ================================================================== //

    public static void main(String[] args) {
        // Exatamente como o professor definiu no Programa 2
        GUI janela = new GUI(CaixaEletronico.class);
        janela.show();
    }
}
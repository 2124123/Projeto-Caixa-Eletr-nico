package caixaeletronico1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * GUI - Interface grafica do Caixa Eletronico.
 * Reproduz exatamente o layout da Figura 1 do enunciado do professor.
 *
 * Uso:
 *   GUI janela = new GUI(CaixaEletronico.class);
 *   janela.show();
 */
public class GUI {

    private JFrame frame;
    private ICaixaEletronico caixa;

    /**
     * Construtor: recebe a classe que implementa ICaixaEletronico,
     * instancia e monta a janela.
     */
    public GUI(Class<?> classe) {
        try {
            this.caixa = (ICaixaEletronico) classe.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Erro ao instanciar a classe: " + e.getMessage());
            System.exit(1);
        }
        construirJanela();
    }

    /** Exibe a janela na tela. */
    public void show() {
        frame.setVisible(true);
    }

    // ------------------------------------------------------------------ //
    //  CONSTRUCAO DA JANELA                                               //
    // ------------------------------------------------------------------ //

    private void construirJanela() {
        frame = new JFrame("Caixa eletronico");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(320, 390);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // Fecha pelo X -> exibe extrato
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exibirExtratoESair();
            }
        });

        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        painel.setBackground(new Color(240, 240, 240));

        // ---------- Modulo do Cliente ----------
        painel.add(rotulo("Modulo do Cliente:"));
        painel.add(Box.createVerticalStrut(6));
        painel.add(botao("Efetuar Saque", e -> efetuarSaque()));
        painel.add(Box.createVerticalStrut(12));

        // ---------- Modulo do Administrador ----------
        painel.add(rotulo("Modulo do Administrador:"));
        painel.add(Box.createVerticalStrut(6));
        painel.add(botao("Relatorio de Cedulas",   e -> mostrarRelatorio()));
        painel.add(Box.createVerticalStrut(5));
        painel.add(botao("Valor total disponivel",  e -> mostrarValorTotal()));
        painel.add(Box.createVerticalStrut(5));
        painel.add(botao("Reposicao de Cedulas",    e -> reporCedulas()));
        painel.add(Box.createVerticalStrut(5));
        painel.add(botao("Cota Minima",             e -> definirCotaMinima()));
        painel.add(Box.createVerticalStrut(12));

        // ---------- Modulo de Ambos ----------
        painel.add(rotulo("Modulo de Ambos:"));
        painel.add(Box.createVerticalStrut(6));
        painel.add(botao("Sair", e -> exibirExtratoESair()));

        frame.setContentPane(painel);
    }

    // ------------------------------------------------------------------ //
    //  ACOES DOS BOTOES                                                   //
    // ------------------------------------------------------------------ //

    /** Botao: Efetuar Saque */
    private void efetuarSaque() {
        String input = JOptionPane.showInputDialog(frame,
                "Informe o valor do saque (R$):", "Efetuar Saque",
                JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        try {
            int valor = Integer.parseInt(input.trim());
            String resultado = caixa.sacar(valor);
            exibirMensagem("Resultado do Saque", resultado);
        } catch (NumberFormatException ex) {
            exibirErro("Valor invalido. Digite apenas numeros inteiros.");
        }
    }

    /** Botao: Relatorio de Cedulas */
    private void mostrarRelatorio() {
        exibirMensagem("Relatorio de Cedulas", caixa.pegaRelatorioCedulas());
    }

    /** Botao: Valor Total Disponivel */
    private void mostrarValorTotal() {
        exibirMensagem("Valor Total Disponivel", caixa.pegaValorTotalDisponivel());
    }

    /** Botao: Reposicao de Cedulas */
    private void reporCedulas() {
        String[] opcoes = {"100", "50", "20", "10", "5", "2"};
        String cedSel = (String) JOptionPane.showInputDialog(
                frame,
                "Selecione o valor da cedula para reposicao:",
                "Reposicao de Cedulas",
                JOptionPane.QUESTION_MESSAGE,
                null, opcoes, opcoes[0]);
        if (cedSel == null) return;

        String qtdStr = JOptionPane.showInputDialog(frame,
                "Informe a quantidade de cedulas de R$ " + cedSel + ",00:",
                "Reposicao de Cedulas", JOptionPane.QUESTION_MESSAGE);
        if (qtdStr == null) return;
        try {
            int qtd = Integer.parseInt(qtdStr.trim());
            String resultado = caixa.reposicaoCedulas(Integer.parseInt(cedSel), qtd);
            exibirMensagem("Reposicao de Cedulas", resultado);
        } catch (NumberFormatException ex) {
            exibirErro("Quantidade invalida. Digite apenas numeros inteiros.");
        }
    }

    /** Botao: Cota Minima */
    private void definirCotaMinima() {
        String input = JOptionPane.showInputDialog(frame,
                "Informe o valor da cota minima (R$):", "Cota Minima",
                JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        try {
            int cota = Integer.parseInt(input.trim());
            String resultado = caixa.armazenaCotaMinima(cota);
            exibirMensagem("Cota Minima", resultado);
        } catch (NumberFormatException ex) {
            exibirErro("Valor invalido. Digite apenas numeros inteiros.");
        }
    }

    /** Botao: Sair - exibe extrato e encerra */
    private void exibirExtratoESair() {
        // Tenta obter extrato se CaixaEletronico tiver o metodo getExtrato()
        String extrato;
        try {
            extrato = (String) caixa.getClass()
                    .getMethod("getExtrato")
                    .invoke(caixa);
        } catch (Exception ex) {
            extrato = "Extrato nao disponivel.";
        }

        // Exibe em area de texto rolavel para ficar mais legivel
        JTextArea area = new JTextArea(extrato);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(frame, scroll,
                "Extrato da Sessao", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    // ------------------------------------------------------------------ //
    //  HELPERS DE UI                                                      //
    // ------------------------------------------------------------------ //

    /** Cria um rotulo (label) de secao alinhado a esquerda. */
    private JLabel rotulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return label;
    }

    /** Cria um botao padrao centralizado com largura maxima. */
    private JButton botao(String texto, ActionListener acao) {
        JButton btn = new JButton(texto);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.addActionListener(acao);
        return btn;
    }

    /** Exibe uma mensagem em caixa de dialogo com area de texto rolavel. */
    private void exibirMensagem(String titulo, String mensagem) {
        JTextArea area = new JTextArea(mensagem);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(380, 220));
        JOptionPane.showMessageDialog(frame, scroll, titulo,
                JOptionPane.INFORMATION_MESSAGE);
    }

    /** Exibe uma mensagem de erro. */
    private void exibirErro(String mensagem) {
        JOptionPane.showMessageDialog(frame, mensagem, "Erro",
                JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------ //
    //  MAIN para teste direto da GUI                                     //
    // ------------------------------------------------------------------ //

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GUI janela = new GUI(CaixaEletronico.class);
            janela.show();
        });
    }
}
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SistemaPassagensUI extends JFrame {

    private static final String CARD_ETAPA1 = "ETAPA1";
    private static final String CARD_ETAPA2 = "ETAPA2";
    private static final String CARD_ETAPA3 = "ETAPA3";
    private static final String CARD_ETAPA4 = "ETAPA4";
    private static final String CARD_ETAPA5 = "ETAPA5";

    private static final Color COR_ATIVA = new Color(33, 97, 140);
    private static final Color COR_CONCLUIDA = new Color(39, 174, 96);
    private static final Color COR_PENDENTE = new Color(189, 195, 199);
    private static final Color COR_ASSENTO_LIVRE = new Color(212, 239, 223);
    private static final Color COR_ASSENTO_OCUPADO = new Color(245, 183, 177);
    private static final Color COR_ASSENTO_SELECIONADO = new Color(52, 152, 219);

    private final RepositorioDados repositorio;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel painelConteudo = new JPanel(cardLayout);
    private final JLabel[] labelsEtapas = new JLabel[5];
    private JLabel labelStatusBanco;

    // estado do fluxo de venda
    private List<Voo> voosEncontrados;
    private Voo vooSelecionado;
    private double valorPassagemAtual;
    private String assentoSelecionado;
    private JButton botaoAssentoSelecionado;
    private Eticket eticketEmitido;
    private File arquivoPdfEmitido;

    // componentes etapa 1
    private JComboBox<Aeroporto> comboOrigem;
    private JComboBox<Aeroporto> comboDestino;
    private JLabel labelResumoRota;

    // componentes etapa 2
    private DefaultTableModel modeloTabelaVoos;
    private JTable tabelaVoos;
    private JLabel labelTituloEtapa2;

    // componentes etapa 3
    private JLabel labelInfoAssento;
    private JPanel painelMapaAssentos;

    // componentes etapa 4
    private JLabel labelResumoPagamento;
    private JTextField campoNome;
    private JTextField campoCpf;
    private JRadioButton radioCredito;
    private JRadioButton radioDebito;
    private JRadioButton radioDinheiro;
    private JTextField campoCartao;
    private JTextField campoMatricula;
    private JLabel labelCartao;
    private JLabel labelMatricula;

    // componentes etapa 5
    private JTextArea areaEticket;
    private JLabel labelStatusEnvio;
    private JButton botaoAbrirPdf;
    private JButton botaoImprimirPdf;

    public SistemaPassagensUI() {
        super("Sistema de Venda de Passagens Aéreas");
        this.repositorio = new RepositorioDados();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(criarCabecalho(), BorderLayout.NORTH);

        painelConteudo.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 16));
        painelConteudo.add(criarPainelEtapa1(), CARD_ETAPA1);
        painelConteudo.add(criarPainelEtapa2(), CARD_ETAPA2);
        painelConteudo.add(criarPainelEtapa3(), CARD_ETAPA3);
        painelConteudo.add(criarPainelEtapa4(), CARD_ETAPA4);
        painelConteudo.add(criarPainelEtapa5(), CARD_ETAPA5);
        add(painelConteudo, BorderLayout.CENTER);

        carregarAeroportos();
        irParaEtapa(1);
    }

    private JPanel criarCabecalho() {
        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBorder(BorderFactory.createEmptyBorder(12, 16, 6, 16));

        JPanel barraInfo = new JPanel(new BorderLayout());
        JLabel titulo = new JLabel("Venda de Passagens Aéreas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        barraInfo.add(titulo, BorderLayout.WEST);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        labelStatusBanco = new JLabel();
        atualizarLabelStatusBanco();

        JButton btnHistorico = new JButton("Histórico de Vendas");
        btnHistorico.addActionListener(e -> abrirDialogoHistorico());

        direita.add(labelStatusBanco);
        direita.add(btnHistorico);
        barraInfo.add(direita, BorderLayout.EAST);

        JPanel barraEtapas = new JPanel(new GridLayout(1, 5, 8, 0));
        String[] nomes = {
                "1. Origem e Destino",
                "2. Voo e Horário",
                "3. Assento",
                "4. Pagamento",
                "5. E-Ticket"
        };
        for (int i = 0; i < nomes.length; i++) {
            JLabel lbl = new JLabel(nomes[i], SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            lbl.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
            labelsEtapas[i] = lbl;
            barraEtapas.add(lbl);
        }

        topo.add(barraInfo, BorderLayout.NORTH);
        topo.add(barraEtapas, BorderLayout.SOUTH);
        return topo;
    }

    private JPanel criarPainelEtapa1() {
        JPanel painel = new JPanel(new BorderLayout(12, 12));

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBorder(BorderFactory.createTitledBorder("Etapa 1 - Selecione o trajeto (voos diretos e com até 2 conexões)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        comboOrigem = new JComboBox<>();
        comboDestino = new JComboBox<>();
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Aeroporto) {
                    Aeroporto a = (Aeroporto) value;
                    setText(a.getCidade() + " - " + a.getEstado() + " (" + a.getSigla() + " - " + a.getAeroporto() + ")");
                }
                return this;
            }
        };
        comboOrigem.setRenderer(renderer);
        comboDestino.setRenderer(renderer);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        centro.add(new JLabel("Aeroporto de Origem:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        centro.add(comboOrigem, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        centro.add(new JLabel("Aeroporto de Destino:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        centro.add(comboDestino, gbc);

        labelResumoRota = new JLabel("Escolha origem e destino diferentes para consultar os voos com vagas.");
        labelResumoRota.setForeground(new Color(70, 70, 70));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        centro.add(labelResumoRota, gbc);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAvancar = new JButton("Buscar Voos Disponíveis ->");
        btnAvancar.addActionListener(e -> avancarEtapa1());
        rodape.add(btnAvancar);

        painel.add(centro, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelEtapa2() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));

        labelTituloEtapa2 = new JLabel("Voos disponíveis para o trajeto selecionado:");
        labelTituloEtapa2.setFont(new Font("SansSerif", Font.BOLD, 14));
        painel.add(labelTituloEtapa2, BorderLayout.NORTH);

        String[] colunas = {"Voo", "Data", "Horário", "Rota / Conexões", "Distância (km)", "Aeronave", "Vagas", "Valor (R$)"};
        modeloTabelaVoos = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaVoos = new JTable(modeloTabelaVoos);
        tabelaVoos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaVoos.setRowHeight(26);
        tabelaVoos.getColumnModel().getColumn(3).setPreferredWidth(230);

        painel.add(new JScrollPane(tabelaVoos), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        JButton btnVoltar = new JButton("<- Voltar");
        btnVoltar.addActionListener(e -> irParaEtapa(1));

        JButton btnAvancar = new JButton("Escolher Assento ->");
        btnAvancar.addActionListener(e -> avancarEtapa2());

        rodape.add(btnVoltar, BorderLayout.WEST);
        rodape.add(btnAvancar, BorderLayout.EAST);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelEtapa3() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));

        JPanel topo = new JPanel(new BorderLayout(8, 4));
        labelInfoAssento = new JLabel("Selecione um assento livre no mapa abaixo:");
        labelInfoAssento.setFont(new Font("SansSerif", Font.BOLD, 13));
        topo.add(labelInfoAssento, BorderLayout.NORTH);

        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        legenda.add(criarTagLegenda("Livre", COR_ASSENTO_LIVRE, Color.BLACK));
        legenda.add(criarTagLegenda("Ocupado", COR_ASSENTO_OCUPADO, Color.BLACK));
        legenda.add(criarTagLegenda("Selecionado", COR_ASSENTO_SELECIONADO, Color.WHITE));
        topo.add(legenda, BorderLayout.SOUTH);

        painelMapaAssentos = new JPanel();
        JScrollPane scrollMapa = new JScrollPane(painelMapaAssentos);
        scrollMapa.getVerticalScrollBar().setUnitIncrement(22);

        JPanel rodape = new JPanel(new BorderLayout());
        JButton btnVoltar = new JButton("<- Voltar");
        btnVoltar.addActionListener(e -> irParaEtapa(2));

        JButton btnAvancar = new JButton("Ir para Pagamento ->");
        btnAvancar.addActionListener(e -> avancarEtapa3());

        rodape.add(btnVoltar, BorderLayout.WEST);
        rodape.add(btnAvancar, BorderLayout.EAST);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(scrollMapa, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelEtapa4() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));

        labelResumoPagamento = new JLabel();
        labelResumoPagamento.setFont(new Font("SansSerif", Font.BOLD, 13));
        labelResumoPagamento.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Etapa 4 - Dados do Passageiro e Pagamento"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        campoNome = new JTextField(28);
        campoCpf = new JTextField(18);
        campoCartao = new JTextField(22);
        campoMatricula = new JTextField(16);

        radioCredito = new JRadioButton("Cartão de Crédito", true);
        radioDebito = new JRadioButton("Cartão de Débito");
        radioDinheiro = new JRadioButton("Dinheiro (requer matrícula do funcionário)");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(radioCredito);
        grupo.add(radioDebito);
        grupo.add(radioDinheiro);

        JPanel painelRadios = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        painelRadios.add(radioCredito);
        painelRadios.add(radioDebito);
        painelRadios.add(radioDinheiro);

        labelCartao = new JLabel("Número do Cartão (mín. 13 dígitos):");
        labelMatricula = new JLabel("Matrícula do Funcionário (ex: FUNC01):");

        radioCredito.addActionListener(e -> atualizarCamposPagamento());
        radioDebito.addActionListener(e -> atualizarCamposPagamento());
        radioDinheiro.addActionListener(e -> atualizarCamposPagamento());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Nome Completo do Passageiro:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(campoNome, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("CPF:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(campoCpf, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Forma de Pagamento:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(painelRadios, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(labelCartao, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(campoCartao, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        form.add(labelMatricula, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(campoMatricula, gbc);

        atualizarCamposPagamento();

        JPanel rodape = new JPanel(new BorderLayout());
        JButton btnVoltar = new JButton("<- Voltar");
        btnVoltar.addActionListener(e -> irParaEtapa(3));

        JButton btnConfirmar = new JButton("Confirmar Pagamento e Emitir E-Ticket ->");
        btnConfirmar.addActionListener(e -> finalizarVendaEtapa4());

        rodape.add(btnVoltar, BorderLayout.WEST);
        rodape.add(btnConfirmar, BorderLayout.EAST);

        painel.add(labelResumoPagamento, BorderLayout.NORTH);
        painel.add(form, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelEtapa5() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("Etapa 5 - E-Ticket Emitido com Sucesso");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        titulo.setForeground(new Color(30, 132, 73));

        areaEticket = new JTextArea();
        areaEticket.setEditable(false);
        areaEticket.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaEticket.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        labelStatusEnvio = new JLabel("Preparando envio ao servidor local...");
        labelStatusEnvio.setFont(new Font("SansSerif", Font.ITALIC, 12));

        JPanel rodape = new JPanel(new BorderLayout(8, 8));
        rodape.add(labelStatusEnvio, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        botaoAbrirPdf = new JButton("Abrir PDF");
        botaoAbrirPdf.addActionListener(e -> abrirPdfGerado());

        botaoImprimirPdf = new JButton("Imprimir PDF");
        botaoImprimirPdf.addActionListener(e -> imprimirPdfGerado());

        JButton btnNovaVenda = new JButton("Nova Venda");
        btnNovaVenda.addActionListener(e -> reiniciarFluxo());

        botoes.add(botaoAbrirPdf);
        botoes.add(botaoImprimirPdf);
        botoes.add(btnNovaVenda);
        rodape.add(botoes, BorderLayout.SOUTH);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(new JScrollPane(areaEticket), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void carregarAeroportos() {
        comboOrigem.removeAllItems();
        comboDestino.removeAllItems();
        List<Aeroporto> aeroportos = repositorio.listarAeroportos();
        for (Aeroporto a : aeroportos) {
            comboOrigem.addItem(a);
            comboDestino.addItem(a);
        }
        if (aeroportos.size() > 1) {
            comboOrigem.setSelectedIndex(0);
            comboDestino.setSelectedIndex(1);
        }
    }

    private void avancarEtapa1() {
        Aeroporto origem = (Aeroporto) comboOrigem.getSelectedItem();
        Aeroporto destino = (Aeroporto) comboDestino.getSelectedItem();

        if (origem == null || destino == null) {
            JOptionPane.showMessageDialog(this, "Selecione os aeroportos de origem e destino.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (origem.getSigla().equalsIgnoreCase(destino.getSigla())) {
            JOptionPane.showMessageDialog(this, "A origem e o destino não podem ser iguais.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        voosEncontrados = repositorio.listarVoosDisponiveis(origem.getSigla(), destino.getSigla());
        atualizarLabelStatusBanco();

        if (voosEncontrados.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Não há voos com vagas disponíveis de " + origem.getCidade() + " para " + destino.getCidade() + ".",
                    "Sem voos disponíveis", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        modeloTabelaVoos.setRowCount(0);
        for (Voo v : voosEncontrados) {
            double preco = CalcPassagem.calcularValorTotalVoo(v);
            modeloTabelaVoos.addRow(new Object[]{
                    v.getCodigoVoo(),
                    v.getHorario().getData(),
                    v.getHorario().getHora(),
                    v.getRota().toString(),
                    String.format(Locale.forLanguageTag("pt-BR"), "%.1f", v.getRota().getDistanciaTotal()),
                    v.getAviao().getPorte().getDescricao(),
                    v.getVagasDisponiveis() + " / " + v.getAviao().getCapacidadeMaxima(),
                    String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", preco)
            });
        }

        labelTituloEtapa2.setText("Voos com vaga: " + origem.getCidade() + " (" + origem.getSigla()
                + ") -> " + destino.getCidade() + " (" + destino.getSigla() + ")");
        irParaEtapa(2);
    }

    private void avancarEtapa2() {
        int linha = tabelaVoos.getSelectedRow();
        if (linha < 0 || voosEncontrados == null || linha >= voosEncontrados.size()) {
            JOptionPane.showMessageDialog(this, "Selecione um voo na tabela para continuar.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        vooSelecionado = voosEncontrados.get(linha);
        if (vooSelecionado.isLotado()) {
            JOptionPane.showMessageDialog(this, "O voo selecionado não possui mais vagas.", "Voo lotado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        valorPassagemAtual = CalcPassagem.calcularValorTotalVoo(vooSelecionado);
        assentoSelecionado = null;
        botaoAssentoSelecionado = null;

        montarMapaAssentos(vooSelecionado);
        atualizarLabelAssento();
        irParaEtapa(3);
    }

    private void montarMapaAssentos(Voo voo) {
        painelMapaAssentos.removeAll();
        Aviao aviao = voo.getAviao();
        int fileiras = aviao.getFileiras();
        int colunas = aviao.getColunas();
        int metade = colunas / 2;
        char[] letras = {'A', 'B', 'C', 'D', 'E', 'F'};

        // +2 colunas na grade: indice da fileira a esquerda e corredor central
        painelMapaAssentos.setLayout(new GridLayout(fileiras + 1, colunas + 2, 4, 4));
        painelMapaAssentos.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        painelMapaAssentos.add(new JLabel("Fil.", SwingConstants.CENTER));
        for (int c = 0; c < colunas; c++) {
            if (c == metade) {
                painelMapaAssentos.add(new JLabel(" ", SwingConstants.CENTER));
            }
            JLabel cab = new JLabel(String.valueOf(letras[c]), SwingConstants.CENTER);
            cab.setFont(new Font("SansSerif", Font.BOLD, 12));
            painelMapaAssentos.add(cab);
        }

        for (int f = 1; f <= fileiras; f++) {
            JLabel lblFil = new JLabel(String.valueOf(f), SwingConstants.CENTER);
            lblFil.setFont(new Font("SansSerif", Font.BOLD, 11));
            painelMapaAssentos.add(lblFil);

            for (int c = 0; c < colunas; c++) {
                if (c == metade) {
                    painelMapaAssentos.add(new JLabel(" ", SwingConstants.CENTER));
                }
                String codigoAssento = f + String.valueOf(letras[c]);
                JButton btn = new JButton(codigoAssento);
                btn.setMargin(new Insets(2, 4, 2, 4));
                btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
                btn.setOpaque(true);

                if (voo.isAssentoOcupado(codigoAssento)) {
                    btn.setEnabled(false);
                    btn.setBackground(COR_ASSENTO_OCUPADO);
                } else {
                    btn.setBackground(COR_ASSENTO_LIVRE);
                    btn.addActionListener(e -> selecionarAssento(codigoAssento, btn));
                }
                painelMapaAssentos.add(btn);
            }
        }

        painelMapaAssentos.revalidate();
        painelMapaAssentos.repaint();
    }

    private void selecionarAssento(String codigoAssento, JButton botao) {
        if (botaoAssentoSelecionado != null) {
            botaoAssentoSelecionado.setBackground(COR_ASSENTO_LIVRE);
            botaoAssentoSelecionado.setForeground(Color.BLACK);
        }
        assentoSelecionado = codigoAssento;
        botaoAssentoSelecionado = botao;
        botao.setBackground(COR_ASSENTO_SELECIONADO);
        botao.setForeground(Color.WHITE);
        atualizarLabelAssento();
    }

    private void atualizarLabelAssento() {
        String escolha = (assentoSelecionado != null) ? assentoSelecionado : "nenhum";
        labelInfoAssento.setText(String.format(Locale.forLanguageTag("pt-BR"),
                "Voo %s (%s) | Portão %s | Vagas livres: %d | Assento selecionado: %s",
                vooSelecionado.getCodigoVoo(),
                vooSelecionado.getHorario().toString(),
                vooSelecionado.getPortaoEmbarque(),
                vooSelecionado.getVagasDisponiveis(),
                escolha));
    }

    private void avancarEtapa3() {
        if (assentoSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Escolha um assento disponível antes de avançar.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        labelResumoPagamento.setText(String.format(Locale.forLanguageTag("pt-BR"),
                "Voo: %s  |  %s  |  Assento: %s  |  Total a pagar: R$ %.2f",
                vooSelecionado.getCodigoVoo(),
                vooSelecionado.getRota().toString(),
                assentoSelecionado,
                valorPassagemAtual));
        irParaEtapa(4);
    }

    private void atualizarCamposPagamento() {
        boolean dinheiro = radioDinheiro.isSelected();
        labelCartao.setVisible(!dinheiro);
        campoCartao.setVisible(!dinheiro);
        labelMatricula.setVisible(dinheiro);
        campoMatricula.setVisible(dinheiro);
    }

    private void finalizarVendaEtapa4() {
        String nome = campoNome.getText().trim();
        String cpf = campoCpf.getText().trim();

        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do passageiro.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cpfDigitos = cpf.replaceAll("\\D", "");
        if (cpfDigitos.length() != 11) {
            JOptionPane.showMessageDialog(this, "Informe um CPF válido com 11 dígitos.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pagamento pagamento;
        if (radioDinheiro.isSelected()) {
            String matricula = campoMatricula.getText().trim();
            pagamento = new PagamentoDinheiro(valorPassagemAtual, matricula);
            if (!pagamento.processarPagamento() || !repositorio.validarMatriculaFuncionario(matricula)) {
                JOptionPane.showMessageDialog(this,
                        "Matrícula do funcionário inválida ou não cadastrada (ex: FUNC01, FUNC02).",
                        "Validação de Pagamento", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            String tipo = radioCredito.isSelected() ? "CRÉDITO" : "DÉBITO";
            String numeroCartao = campoCartao.getText().replaceAll("\\s+", "");
            pagamento = new PagamentoCartao(valorPassagemAtual, numeroCartao, tipo);
            if (!pagamento.processarPagamento()) {
                JOptionPane.showMessageDialog(this,
                        "Número de cartão inválido (informe pelo menos 13 dígitos).",
                        "Validação de Pagamento", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            Cliente cliente = new Cliente(cpf, nome);
            eticketEmitido = new Eticket(cliente, vooSelecionado, assentoSelecionado, pagamento);

            arquivoPdfEmitido = GeradorEticketPDF.gerarPDF(eticketEmitido, "etickets_gerados");
            String avisoBanco = repositorio.registrarVenda(eticketEmitido, arquivoPdfEmitido.getAbsolutePath());
            atualizarLabelStatusBanco();

            exibirResumoEticket(avisoBanco);
            irParaEtapa(5);

            // envia o PDF em segundo plano para nao travar a interface grafica
            EnvioServidorThread envio = new EnvioServidorThread(
                    eticketEmitido.getNumeroEticket(),
                    arquivoPdfEmitido,
                    repositorio.isBancoOnline() && avisoBanco == null,
                    msg -> SwingUtilities.invokeLater(() -> labelStatusEnvio.setText(msg))
            );
            envio.start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível concluir a venda: " + ex.getMessage(),
                    "Erro na Emissão", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exibirResumoEticket(String avisoBanco) {
        Cliente c = eticketEmitido.getCliente();
        Voo v = eticketEmitido.getVoo();
        Pagamento pg = eticketEmitido.getPagamento();

        String infoPag;
        if (pg instanceof PagamentoCartao) {
            PagamentoCartao pc = (PagamentoCartao) pg;
            String num = pc.getNumCartao();
            String finais = num.length() >= 4 ? num.substring(num.length() - 4) : "****";
            infoPag = "Cartão de " + pc.getTipo() + " (final " + finais + ")";
        } else {
            PagamentoDinheiro pd = (PagamentoDinheiro) pg;
            infoPag = "Dinheiro (confirmado pela matrícula " + pd.getMatriculaFunc() + ")";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("E-TICKET: ").append(eticketEmitido.getNumeroEticket()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Passageiro : ").append(c.getNome()).append("\n");
        sb.append("CPF        : ").append(c.getCpf()).append("\n");
        sb.append("Voo        : ").append(v.getCodigoVoo()).append("  |  Portão: ").append(v.getPortaoEmbarque()).append("\n");
        sb.append("Data/Hora  : ").append(v.getHorario().toString()).append("\n");
        sb.append("Rota       : ").append(v.getRota().toString()).append("\n");
        sb.append(String.format(Locale.forLanguageTag("pt-BR"), "Distância  : %.1f km%n", v.getRota().getDistanciaTotal()));
        sb.append("Aeronave   : ").append(v.getAviao().getPorte().getDescricao()).append("\n");
        sb.append("Assento    : ").append(eticketEmitido.getNumCadeira()).append("\n");
        sb.append("Pagamento  : ").append(infoPag).append("\n");
        sb.append(String.format(Locale.forLanguageTag("pt-BR"), "Valor Total: R$ %.2f%n", pg.getvalorTotal()));
        sb.append("------------------------------------------------------------\n");
        sb.append("PDF gerado : ").append(arquivoPdfEmitido.getAbsolutePath()).append("\n");
        if (avisoBanco != null) {
            sb.append("Observação : ").append(avisoBanco).append("\n");
        }

        areaEticket.setText(sb.toString());
        areaEticket.setCaretPosition(0);
    }

    private void abrirPdfGerado() {
        if (arquivoPdfEmitido == null || !arquivoPdfEmitido.exists()) {
            JOptionPane.showMessageDialog(this, "Arquivo PDF não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(arquivoPdfEmitido);
            } else {
                JOptionPane.showMessageDialog(this, "Abra manualmente o arquivo em:\n" + arquivoPdfEmitido.getAbsolutePath());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não foi possível abrir o PDF: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void imprimirPdfGerado() {
        if (arquivoPdfEmitido == null || !arquivoPdfEmitido.exists()) {
            JOptionPane.showMessageDialog(this, "Arquivo PDF não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.PRINT)) {
                Desktop.getDesktop().print(arquivoPdfEmitido);
            } else {
                abrirPdfGerado();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não foi possível enviar para impressora. Abrindo o PDF...", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            abrirPdfGerado();
        }
    }

    private void reiniciarFluxo() {
        vooSelecionado = null;
        assentoSelecionado = null;
        botaoAssentoSelecionado = null;
        eticketEmitido = null;
        arquivoPdfEmitido = null;
        campoNome.setText("");
        campoCpf.setText("");
        campoCartao.setText("");
        campoMatricula.setText("");
        radioCredito.setSelected(true);
        atualizarCamposPagamento();
        irParaEtapa(1);
    }

    private void abrirDialogoHistorico() {
        List<String[]> linhas = repositorio.listarHistoricoVendas();
        String[] cols = {"E-Ticket", "Emissão", "CPF", "Passageiro", "Voo", "Assento", "Valor (R$)", "Pagamento", "Detalhe"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (String[] l : linhas) {
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length && i < l.length; i++) {
                row[i] = l[i];
            }
            model.addRow(row);
        }

        JTable tabela = new JTable(model);
        tabela.setRowHeight(24);

        JDialog dialog = new JDialog(this, "Histórico de Vendas Registradas", true);
        dialog.setSize(820, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JLabel rodape = new JLabel("Total de vendas recuperadas do arquivo local: " + linhas.size());
        rodape.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));
        dialog.add(rodape, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void irParaEtapa(int numeroEtapa) {
        for (int i = 0; i < labelsEtapas.length; i++) {
            if (i + 1 < numeroEtapa) {
                labelsEtapas[i].setBackground(COR_CONCLUIDA);
            } else if (i + 1 == numeroEtapa) {
                labelsEtapas[i].setBackground(COR_ATIVA);
            } else {
                labelsEtapas[i].setBackground(COR_PENDENTE);
            }
        }
        cardLayout.show(painelConteudo, "ETAPA" + numeroEtapa);
    }

    private void atualizarLabelStatusBanco() {
        if (repositorio.isBancoOnline()) {
            labelStatusBanco.setText("MySQL: Conectado");
            labelStatusBanco.setForeground(new Color(30, 132, 73));
        } else {
            labelStatusBanco.setText("MySQL: Offline (modo arquivo local)");
            labelStatusBanco.setForeground(new Color(183, 149, 11));
        }
    }

    private JLabel criarTagLegenda(String texto, Color fundo, Color corTexto) {
        JLabel lbl = new JLabel("  " + texto + "  ");
        lbl.setOpaque(true);
        lbl.setBackground(fundo);
        lbl.setForeground(corTexto);
        lbl.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return lbl;
    }
}

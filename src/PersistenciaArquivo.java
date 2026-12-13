import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PersistenciaArquivo {

    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO_VENDAS = "vendas_historico.csv";

    // retorna os assentos ja gravados em arquivo para o voo informado
    public static synchronized Set<String> carregarAssentosOcupados(String codigoVoo) {
        Set<String> assentos = new LinkedHashSet<>();
        File arquivo = obterArquivoAssentos(codigoVoo);
        if (!arquivo.exists()) {
            return assentos;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String assento = linha.trim();
                if (!assento.isEmpty()) {
                    assentos.add(assento);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler arquivo de assentos de " + codigoVoo + ": " + e.getMessage());
        }
        return assentos;
    }

    public static synchronized void salvarAssentoOcupado(String codigoVoo, String numCadeira) throws IOException {
        Set<String> assentos = carregarAssentosOcupados(codigoVoo);
        if (assentos.contains(numCadeira)) {
            return;
        }
        assentos.add(numCadeira);

        File arquivo = obterArquivoAssentos(codigoVoo);
        garantirPastaDados();

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo, false), StandardCharsets.UTF_8))) {
            for (String a : assentos) {
                bw.write(a);
                bw.newLine();
            }
        }
    }

    // grava uma linha de recuperacao para cada venda concluida
    public static synchronized void registrarVendaEmArquivo(Eticket eticket, String caminhoPdf) throws IOException {
        garantirPastaDados();
        File arquivo = new File(PASTA_DADOS, ARQUIVO_VENDAS);
        boolean novoArquivo = !arquivo.exists() || arquivo.length() == 0;

        String dataHora = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        Pagamento pg = eticket.getPagamento();
        String forma = "OUTRO";
        String detalhe = "-";

        if (pg instanceof PagamentoCartao) {
            PagamentoCartao pc = (PagamentoCartao) pg;
            forma = pc.getTipo().toUpperCase();
            String num = pc.getNumCartao();
            detalhe = (num != null && num.length() >= 4) ? "final " + num.substring(num.length() - 4) : "****";
        } else if (pg instanceof PagamentoDinheiro) {
            PagamentoDinheiro pd = (PagamentoDinheiro) pg;
            forma = "DINHEIRO";
            detalhe = "mat " + pd.getMatriculaFunc();
        }

        String linha = String.join(";",
                limparCsv(eticket.getNumeroEticket()),
                dataHora,
                limparCsv(eticket.getCliente().getCpf()),
                limparCsv(eticket.getCliente().getNome()),
                limparCsv(eticket.getVoo().getCodigoVoo()),
                limparCsv(eticket.getNumCadeira()),
                String.format(Locale.US, "%.2f", pg.getvalorTotal()),
                limparCsv(forma),
                limparCsv(detalhe),
                limparCsv(caminhoPdf != null ? caminhoPdf : "-")
        );

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo, true), StandardCharsets.UTF_8))) {
            if (novoArquivo) {
                bw.write("eticket;data_emissao;cpf;passageiro;voo;assento;valor;pagamento;detalhe;pdf");
                bw.newLine();
            }
            bw.write(linha);
            bw.newLine();
        }
    }

    public static synchronized List<String[]> listarHistoricoVendas() {
        List<String[]> registros = new ArrayList<>();
        File arquivo = new File(PASTA_DADOS, ARQUIVO_VENDAS);
        if (!arquivo.exists()) {
            return registros;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            boolean cabecalho = true;
            while ((linha = br.readLine()) != null) {
                if (cabecalho) {
                    cabecalho = false;
                    continue;
                }
                if (!linha.trim().isEmpty()) {
                    registros.add(linha.split(";", -1));
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler historico de vendas: " + e.getMessage());
        }
        return registros;
    }

    private static File obterArquivoAssentos(String codigoVoo) {
        String seguro = codigoVoo.replaceAll("[^a-zA-Z0-9_-]", "_");
        return new File(PASTA_DADOS, "assentos_" + seguro + ".txt");
    }

    private static void garantirPastaDados() {
        File dir = new File(PASTA_DADOS);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static String limparCsv(String valor) {
        if (valor == null) return "";
        return valor.replace(";", ",").replace("\n", " ").replace("\r", " ").trim();
    }
}

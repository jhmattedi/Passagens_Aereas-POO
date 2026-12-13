import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GeradorEticketPDF {

    // encoding das fontes padrao do PDF para manter acentos em portugues
    private static final Charset WIN_ANSI = Charset.forName("windows-1252");

    public static File gerarPDF(Eticket eticket, String pastaDestino) throws IOException {
        File diretorio = new File(pastaDestino);
        if (!diretorio.exists()) {
            diretorio.mkdirs();
        }

        // evita caracteres invalidos no nome do arquivo
        String nomeArquivo = "eticket_" + eticket.getNumeroEticket().replaceAll("[^a-zA-Z0-9_-]", "_") + ".pdf";
        File arquivoPdf = new File(diretorio, nomeArquivo);

        String conteudoPagina = montarConteudoTicket(eticket);
        byte[] bytesPdf = construirDocumentoPDF(conteudoPagina);

        try (FileOutputStream fos = new FileOutputStream(arquivoPdf)) {
            fos.write(bytesPdf);
        }

        return arquivoPdf;
    }

    private static String montarConteudoTicket(Eticket eticket) {
        Cliente cliente = eticket.getCliente();
        Voo voo = eticket.getVoo();
        Rota rota = voo.getRota();
        Horario horario = voo.getHorario();
        Pagamento pagamento = eticket.getPagamento();

        String origem = (rota.getOrigem() != null)
                ? rota.getOrigem().getCidade() + " (" + rota.getOrigem().getSigla() + ")"
                : "-";
        String destino = (rota.getDestino() != null)
                ? rota.getDestino().getCidade() + " (" + rota.getDestino().getSigla() + ")"
                : "-";

        String formaPagamento = "N/A";
        String detalhePagamento = "-";
        if (pagamento instanceof PagamentoCartao) {
            PagamentoCartao pc = (PagamentoCartao) pagamento;
            formaPagamento = "Cartão de " + pc.getTipo();
            String num = pc.getNumCartao();
            String finais = (num != null && num.length() >= 4) ? num.substring(num.length() - 4) : "****";
            detalhePagamento = "Cartão final: **** " + finais;
        } else if (pagamento instanceof PagamentoDinheiro) {
            PagamentoDinheiro pd = (PagamentoDinheiro) pagamento;
            formaPagamento = "Dinheiro";
            detalhePagamento = "Confirmado pela matrícula: " + pd.getMatriculaFunc();
        }

        String valorFormatado = String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", pagamento.getvalorTotal());
        String distanciaFormatada = String.format(Locale.forLanguageTag("pt-BR"), "%.1f km", rota.getDistanciaTotal());

        StringBuilder sb = new StringBuilder();

        // borda externa e divisorias em coordenadas PDF (origem no canto inferior esquerdo da pagina A4)
        sb.append("0.8 w\n");
        sb.append("40 435 515 365 re S\n");
        sb.append("40 740 m 555 740 l S\n");
        sb.append("40 520 m 555 520 l S\n");

        escreverTexto(sb, "F2", 16, 55, 772, "E-TICKET - BILHETE DE PASSAGEM AÉREA");
        escreverTexto(sb, "F2", 11, 55, 750, "Número do E-Ticket: " + eticket.getNumeroEticket());

        escreverTexto(sb, "F2", 12, 55, 720, "DADOS DO PASSAGEIRO");
        escreverTexto(sb, "F1", 11, 55, 702, "Passageiro: " + cliente.getNome());
        escreverTexto(sb, "F1", 11, 55, 686, "CPF: " + cliente.getCpf());

        escreverTexto(sb, "F2", 12, 55, 658, "DADOS DO VOO");
        escreverTexto(sb, "F1", 11, 55, 640, "Código do Voo: " + voo.getCodigoVoo() + "   |   Portão de Embarque: " + voo.getPortaoEmbarque());
        escreverTexto(sb, "F1", 11, 55, 624, "Data: " + horario.getData() + "   |   Horário: " + horario.getHora() + "   |   Assento: " + eticket.getNumCadeira());
        escreverTexto(sb, "F1", 11, 55, 608, "Origem: " + origem);
        escreverTexto(sb, "F1", 11, 55, 592, "Destino: " + destino);
        escreverTexto(sb, "F1", 10, 55, 576, "Rota: " + rota.toString());
        escreverTexto(sb, "F1", 11, 55, 560, "Distância Total: " + distanciaFormatada);
        escreverTexto(sb, "F1", 11, 55, 544, "Aeronave: " + voo.getAviao().getPorte().getDescricao());

        escreverTexto(sb, "F2", 12, 55, 500, "PAGAMENTO");
        escreverTexto(sb, "F1", 11, 55, 482, "Forma de Pagamento: " + formaPagamento);
        escreverTexto(sb, "F1", 11, 55, 466, detalhePagamento);
        escreverTexto(sb, "F2", 12, 55, 448, "Valor Total: " + valorFormatado);

        return sb.toString();
    }

    // comandos PDF: BT/ET delimitam o texto, Tf define fonte/tamanho, Td posiciona e Tj desenha a string
    private static void escreverTexto(StringBuilder sb, String fonte, int tamanho, int x, int y, String texto) {
        sb.append("BT /").append(fonte).append(" ").append(tamanho).append(" Tf ")
          .append(x).append(" ").append(y).append(" Td (")
          .append(escaparTextoPdf(texto))
          .append(") Tj ET\n");
    }

    // parenteses e barra invertida precisam de escape dentro de strings literais no PDF
    private static String escaparTextoPdf(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)");
    }

    // monta a estrutura minima de um arquivo PDF 1.4 em A4 (595x842 pt) com Helvetica normal (F1) e negrito (F2)
    private static byte[] construirDocumentoPDF(String conteudoStream) throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        byte[] streamBytes = conteudoStream.getBytes(WIN_ANSI);

        escreverAscii(pdf, "%PDF-1.4\n");

        offsets.add(pdf.size());
        escreverAscii(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(pdf.size());
        escreverAscii(pdf, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(pdf.size());
        escreverAscii(pdf, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Contents 4 0 R /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> >>\nendobj\n");

        offsets.add(pdf.size());
        escreverAscii(pdf, "4 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
        pdf.write(streamBytes);
        escreverAscii(pdf, "\nendstream\nendobj\n");

        offsets.add(pdf.size());
        escreverAscii(pdf, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        offsets.add(pdf.size());
        escreverAscii(pdf, "6 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        // tabela xref registra o offset em bytes de cada objeto para o leitor localizar os elementos
        int xrefOffset = pdf.size();
        escreverAscii(pdf, "xref\n0 " + (offsets.size() + 1) + "\n");
        escreverAscii(pdf, "0000000000 65535 f \n");
        for (int offset : offsets) {
            escreverAscii(pdf, String.format(Locale.US, "%010d 00000 n \n", offset));
        }

        escreverAscii(pdf, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\n");
        escreverAscii(pdf, "startxref\n" + xrefOffset + "\n%%EOF\n");

        return pdf.toByteArray();
    }

    private static void escreverAscii(ByteArrayOutputStream out, String texto) throws IOException {
        out.write(texto.getBytes(WIN_ANSI));
    }
}

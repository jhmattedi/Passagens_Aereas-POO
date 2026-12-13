import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorEticket implements Runnable {

    public static final int PORTA_PADRAO = 5555;
    private static final String PASTA_SERVIDOR = "servidor_etickets";

    private final int porta;
    private volatile boolean executando = true;

    public ServidorEticket(int porta) {
        this.porta = porta;
    }

    public static void main(String[] args) {
        System.out.println("Iniciando servidor local de e-tickets na porta " + PORTA_PADRAO + "...");
        new ServidorEticket(PORTA_PADRAO).run();
    }

    // inicia o servidor em daemon thread caso a porta ainda esteja livre
    public static void iniciarEmSegundoPlano() {
        Thread t = new Thread(new ServidorEticket(PORTA_PADRAO), "ServidorEticket-Main");
        t.setDaemon(true);
        t.start();
    }

    @Override
    public void run() {
        File dir = new File(PASTA_SERVIDOR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (ServerSocket serverSocket = new ServerSocket(porta)) {
            while (executando) {
                Socket cliente = serverSocket.accept();
                // cada recebimento roda em uma thread separada para nao bloquear outros envios
                Thread worker = new Thread(() -> tratarCliente(cliente), "ServidorEticket-Worker");
                worker.setDaemon(true);
                worker.start();
            }
        } catch (BindException e) {
            // porta ja ocupada por outra instancia do servidor local
        } catch (IOException e) {
            if (executando) {
                System.err.println("Erro no servidor de e-tickets: " + e.getMessage());
            }
        }
    }

    private void tratarCliente(Socket socket) {
        try (Socket s = socket;
             DataInputStream in = new DataInputStream(s.getInputStream());
             DataOutputStream out = new DataOutputStream(s.getOutputStream())) {

            String numeroEticket = in.readUTF();
            String nomeArquivo = new File(in.readUTF()).getName();
            long tamanho = in.readLong();

            if (tamanho <= 0 || tamanho > 20 * 1024 * 1024) {
                out.writeUTF("ERRO: tamanho de arquivo invalido");
                return;
            }

            File destino = new File(PASTA_SERVIDOR, nomeArquivo);
            try (FileOutputStream fos = new FileOutputStream(destino)) {
                byte[] buffer = new byte[4096];
                long restante = tamanho;
                while (restante > 0) {
                    int lido = in.read(buffer, 0, (int) Math.min(buffer.length, restante));
                    if (lido == -1) {
                        throw new IOException("Conexao encerrada antes do fim do arquivo.");
                    }
                    fos.write(buffer, 0, lido);
                    restante -= lido;
                }
            }

            System.out.println("[Servidor] E-ticket " + numeroEticket + " recebido em " + destino.getPath());
            out.writeUTF("OK");
            out.flush();
        } catch (IOException e) {
            System.err.println("[Servidor] Falha ao receber e-ticket: " + e.getMessage());
        }
    }
}

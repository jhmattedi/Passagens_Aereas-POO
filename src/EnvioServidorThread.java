import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.function.Consumer;

public class EnvioServidorThread extends Thread {

    private final String numeroEticket;
    private final File arquivoPdf;
    private final String host;
    private final int porta;
    private final boolean atualizarBanco;
    private final Consumer<String> callbackStatus;

    public EnvioServidorThread(String numeroEticket, File arquivoPdf, boolean atualizarBanco, Consumer<String> callbackStatus) {
        this(numeroEticket, arquivoPdf, "127.0.0.1", ServidorEticket.PORTA_PADRAO, atualizarBanco, callbackStatus);
    }

    public EnvioServidorThread(String numeroEticket, File arquivoPdf, String host, int porta,
                               boolean atualizarBanco, Consumer<String> callbackStatus) {
        super("EnvioEticket-" + numeroEticket);
        this.numeroEticket = numeroEticket;
        this.arquivoPdf = arquivoPdf;
        this.host = host;
        this.porta = porta;
        this.atualizarBanco = atualizarBanco;
        this.callbackStatus = callbackStatus;
    }

    @Override
    public void run() {
        notificar("Enviando PDF ao servidor local...");

        try (Socket socket = new Socket(host, porta);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream());
             FileInputStream fis = new FileInputStream(arquivoPdf)) {

            out.writeUTF(numeroEticket);
            out.writeUTF(arquivoPdf.getName());
            out.writeLong(arquivoPdf.length());

            byte[] buffer = new byte[4096];
            int lido;
            while ((lido = fis.read(buffer)) != -1) {
                out.write(buffer, 0, lido);
            }
            out.flush();

            String resposta = in.readUTF();
            if ("OK".equals(resposta)) {
                if (atualizarBanco) {
                    try {
                        new VendaDAO().marcarEnviadoServidor(numeroEticket);
                    } catch (Exception e) {
                        notificar("PDF enviado ao servidor (aviso ao atualizar status no banco: " + e.getMessage() + ")");
                        return;
                    }
                }
                notificar("PDF enviado e armazenado no servidor local com sucesso.");
            } else {
                notificar("Servidor retornou erro: " + resposta);
            }
        } catch (IOException e) {
            notificar("Nao foi possivel enviar ao servidor local (" + e.getMessage() + "). PDF salvo localmente.");
        }
    }

    private void notificar(String mensagem) {
        if (callbackStatus != null) {
            callbackStatus.accept(mensagem);
        }
    }
}

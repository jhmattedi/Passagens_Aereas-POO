import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // garante que o servidor local de recebimento de PDF esteja ativo na porta 5555
        ServidorEticket.iniciarEmSegundoPlano();

        SwingUtilities.invokeLater(() -> {
            SistemaPassagensUI tela = new SistemaPassagensUI();
            tela.setVisible(true);
        });
    }
}

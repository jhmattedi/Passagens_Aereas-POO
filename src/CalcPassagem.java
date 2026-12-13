import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class CalcPassagem {
    // fator de conversao usado para aplicar a tabela de preco por milha
    private static final double KM_POR_MILHA = 1.60934;

    private static final List<String> FERIADOS_NACIONAIS = Arrays.asList(
            "01/01", "21/04", "01/05", "07/09", "12/10", "02/11", "15/11", "20/11", "25/12"
    );

    public static double calcularValorTotalVoo(Voo voo) {
        double total = 0.0;
        for (Conexoes trecho : voo.getRota().getConexoes()) {
            total += calcularValorTrecho(trecho, voo);
        }
        return total;
    }

    // converte km para milhas antes de aplicar os multiplicadores da formula
    public static double calcularValorTrecho(Conexoes trecho, Voo voo) {
        double distMilhas = trecho.getDistanciaKm() / KM_POR_MILHA;
        double milha = getPrecoPorMilha(distMilhas);
        double per = getFatorPeriodo(voo.getHorario().getData());
        double duffs = getFatorDia(voo.getHorario().getData());
        double ret = getFatorRetorno(voo.getHorario().getIntervaloRetornoDias());
        double proc = getFatorProcura(voo.getPercentualVagas());

        return distMilhas * milha * per * duffs * ret * proc;
    }

    private static double getPrecoPorMilha(double distMilhas) {
        if (distMilhas <= 500.0) return 0.36;
        if (distMilhas <= 800.0) return 0.29;
        return 0.25;
    }

    private static double getFatorPeriodo(String dataStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date dataVoo = sdf.parse(dataStr);

            // zera a hora do dia atual para calcular a diferenca exata em dias
            Calendar calHoje = Calendar.getInstance();
            calHoje.set(Calendar.HOUR_OF_DAY, 0);
            calHoje.set(Calendar.MINUTE, 0);
            calHoje.set(Calendar.SECOND, 0);
            calHoje.set(Calendar.MILLISECOND, 0);

            long diffMillis = dataVoo.getTime() - calHoje.getTimeInMillis();
            long dias = diffMillis / (1000L * 60 * 60 * 24);

            if (dias <= 3) return 4.52;
            if (dias <= 6) return 3.21;
            if (dias <= 10) return 2.25;
            if (dias <= 15) return 1.98;
            if (dias <= 20) return 1.78;
            if (dias <= 30) return 1.65;
            return 1.45;
        } catch (ParseException e) {
            return 1.45;
        }
    }

    // verifica primeiro se e feriado nacional (dd/MM) e depois se cai no fim de semana
    private static double getFatorDia(String dataStr) {
        if (dataStr != null && dataStr.length() >= 5) {
            String diaMes = dataStr.substring(0, 5);
            if (FERIADOS_NACIONAIS.contains(diaMes)) {
                return 3.56;
            }
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            Date dataVoo = sdf.parse(dataStr);
            Calendar cal = Calendar.getInstance();
            cal.setTime(dataVoo);
            int diaSemana = cal.get(Calendar.DAY_OF_WEEK);

            if (diaSemana == Calendar.SATURDAY || diaSemana == Calendar.SUNDAY) {
                return 1.21;
            }
        } catch (ParseException e) {
            // mantem fator de dia util
        }
        return 1.00;
    }

    // diasRetorno <= 0 indica passagem apenas de ida
    private static double getFatorRetorno(int diasRetorno) {
        if (diasRetorno <= 0 || diasRetorno >= 9) return 1.00;
        if (diasRetorno <= 2) return 1.09;
        if (diasRetorno <= 5) return 1.05;
        return 1.02;
    }

    // quanto menos vagas disponiveis, maior o multiplicador
    private static double getFatorProcura(double percentualVagas) {
        if (percentualVagas > 90.0) return 0.75;
        if (percentualVagas >= 70.0) return 0.85;
        if (percentualVagas >= 60.0) return 0.95;
        if (percentualVagas >= 40.0) return 1.00;
        if (percentualVagas >= 20.0) return 1.15;
        if (percentualVagas >= 10.0) return 1.20;
        return 1.35;
    }
}

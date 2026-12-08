import java.text.ParseException; //import p caso seja digitado uma data impossivel
import java.text.SimpleDateFormat; //import q le o texto em um padrao de dia/mes/ano
import java.util.Arrays;
import java.util.Calendar;
/*import q e basicamente um calendario, depois de termos a data do voo
é so ''jogar p dentro'' desse calendar
*/
import java.util.Date;
import java.util.List;

//a maioria dos metodos sao static pra conseguir serem ''puxados'' d qualquer lugar do sistema
public class CalcPassagem {
    private static final List<String> FERIADOS_NACIONAIS = Arrays.asList(
            "01/01", "21/04", "01/05", "07/09", "12/10", "02/11", "15/11", "20/11", "25/12"
    );
    //soma basica de cada trecho, percorre a lista de voo.getrota e vai somando as conexoes
    public static double calcularValorTotalVoo(Voo voo) {
        double total = 0.0;
        for (Conexoes trecho : voo.getRota().getConexoes()) {
            total += calcularValorTrecho(trecho, voo);
        }
        return total;
    }
    //metodo pra calcular o valor de um trecho, chama cada um dos metodos q calcula o preco
    public static double calcularValorTrecho(Conexoes trecho, Voo voo) {
        double dist = trecho.getDistanciaMilhas();
        double milha = getPrecoPorMilha(dist);
        double per = getFatorPeriodo(voo.getHorario().getData());
        double duffs = getFatorDia(voo.getHorario().getData());
        double ret = getFatorRetorno(voo.getHorario().getIntervaloRetornoDias());
        double proc = getFatorProcura(voo.getPercentualVagas());

        return dist * milha * per * duffs * ret * proc;
    }
    /*
    aqui cada um dos metodos calcula o valor separadamente seguindo o algoritmo dado
    referente a tudo q muda o valor da passagem
    */
    private static double getPrecoPorMilha(double dist) {
        if (dist <= 500.0) return 0.36;
        if (dist <= 800.0) return 0.29;
        return 0.25;
    }

    private static double getFatorPeriodo(String dataStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date dataVoo = sdf.parse(dataStr);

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
            // Mantém dia útil como padrão
        }
        return 1.00;
    }

    private static double getFatorRetorno(int diasRetorno) {
        if (diasRetorno <= 0 || diasRetorno >= 9) return 1.00;
        if (diasRetorno <= 2) return 1.09;
        if (diasRetorno <= 5) return 1.05;
        return 1.02;
    }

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
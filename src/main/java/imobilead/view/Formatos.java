package imobilead.view;

import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Conversao entre o que o usuario ve/digita e os tipos do Java (dinheiro e datas).
 * Isto e responsabilidade da apresentacao: so muda a forma de exibir, nao a regra.
 */
public final class Formatos {

    private Formatos() { }

    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** 350000.0 -> "R$ 350.000,00" */
    public static String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(BRASIL).format(valor);
    }

    /** LocalDate -> "30/11/2026" (ou "-" se nao houver data) */
    public static String data(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    /**
     * Converte o texto digitado em numero. Aceita "350000", "350000.50",
     * "350.000,50" e "R$ 350.000,50".
     * @throws NumberFormatException se o texto nao for um numero
     */
    public static double lerNumero(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new NumberFormatException("vazio");
        }
        String limpo = texto.replace("R$", "").replace(" ", "").replace(" ", "").trim();
        if (limpo.contains(",")) {
            try {
                return NumberFormat.getNumberInstance(BRASIL).parse(limpo).doubleValue();
            } catch (ParseException e) {
                throw new NumberFormatException(texto);
            }
        }
        return Double.parseDouble(limpo);
    }

    /** Numero para colocar de volta num campo de texto ao editar (sem "R$"). */
    public static String numeroParaCampo(double valor) {
        NumberFormat f = NumberFormat.getNumberInstance(BRASIL);
        f.setMinimumFractionDigits(2);
        f.setMaximumFractionDigits(2);
        return f.format(valor);
    }
}

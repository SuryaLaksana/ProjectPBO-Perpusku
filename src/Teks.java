import java.text.NumberFormat;
import java.util.Locale;

public class Teks {
    public static String rupiah(int nilai) {
        return "Rp" + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }
}
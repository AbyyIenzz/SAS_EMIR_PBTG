package sas_emir_pbtg.model;

import java.util.Locale;
import java.util.Map;

public final class FormatUang {

    private FormatUang() {
    }

    public static String rupiah(long nilai) {
        return String.format(Locale.US, "%,d", nilai).replace(',', '.');
    }

    public static long dariMap(Map<String, Object> data, String kunci) {
        Object nilai = data.get(kunci);
        if (nilai instanceof Number angka) {
            return angka.longValue();
        }
        return 0;
    }

    public static int dariMapInt(Map<String, Object> data, String kunci) {
        Object nilai = data.get(kunci);
        if (nilai instanceof Number angka) {
            return angka.intValue();
        }
        return 0;
    }

    public static boolean dariMapBool(Map<String, Object> data, String kunci) {
        return Boolean.TRUE.equals(data.get(kunci));
    }
}

package sas_emir_pbtg.storage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class JsonUtil {

    private JsonUtil() {
    }

    public static String toJson(Object value) {
        StringBuilder hasil = new StringBuilder();
        tulis(value, hasil);
        return hasil.toString();
    }

    private static void tulis(Object value, StringBuilder hasil) {
        if (value == null) {
            hasil.append("null");
        } else if (value instanceof String teks) {
            hasil.append('"');
            lewati(teks, hasil);
            hasil.append('"');
        } else if (value instanceof Number || value instanceof Boolean) {
            hasil.append(value);
        } else if (value instanceof Map<?, ?> peta) {
            hasil.append('{');
            boolean pertama = true;
            for (Map.Entry<?, ?> entri : peta.entrySet()) {
                if (!pertama) {
                    hasil.append(',');
                }
                pertama = false;
                tulis(String.valueOf(entri.getKey()), hasil);
                hasil.append(':');
                tulis(entri.getValue(), hasil);
            }
            hasil.append('}');
        } else if (value instanceof Iterable<?> daftar) {
            hasil.append('[');
            boolean pertama = true;
            for (Object item : daftar) {
                if (!pertama) {
                    hasil.append(',');
                }
                pertama = false;
                tulis(item, hasil);
            }
            hasil.append(']');
        } else {
            hasil.append('"');
            lewati(String.valueOf(value), hasil);
            hasil.append('"');
        }
    }

    private static void lewati(String teks, StringBuilder hasil) {
        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            switch (c) {
                case '"' -> hasil.append("\\\"");
                case '\\' -> hasil.append("\\\\");
                case '\b' -> hasil.append("\\b");
                case '\f' -> hasil.append("\\f");
                case '\n' -> hasil.append("\\n");
                case '\r' -> hasil.append("\\r");
                case '\t' -> hasil.append("\\t");
                default -> {
                    if (c < 0x20) {
                        hasil.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        hasil.append(c);
                    }
                }
            }
        }
    }

    public static Object parse(String teks) {
        Parser parser = new Parser(teks);
        Object hasil = parser.nilai();
        parser.lewatiSpasi();
        if (!parser.selesai()) {
            throw new IllegalArgumentException("Karakter tidak dikenal setelah JSON: " + parser.posisi());
        }
        return hasil;
    }

    private static final class Parser {

        private final String teks;
        private int posisi;

        private Parser(String teks) {
            this.teks = teks;
        }

        private int posisi() {
            return posisi;
        }

        private boolean selesai() {
            return posisi >= teks.length();
        }

        private char intip() {
            if (selesai()) {
                throw new IllegalArgumentException("JSON terpotong");
            }
            return teks.charAt(posisi);
        }

        private char ambil() {
            char c = intip();
            posisi++;
            return c;
        }

        private void lewatiSpasi() {
            while (!selesai() && Character.isWhitespace(teks.charAt(posisi))) {
                posisi++;
            }
        }

        private void harap(String kata) {
            for (int i = 0; i < kata.length(); i++) {
                if (ambil() != kata.charAt(i)) {
                    throw new IllegalArgumentException("JSON tidak valid, mengharapkan " + kata);
                }
            }
        }

        private Object nilai() {
            lewatiSpasi();
            char c = intip();
            return switch (c) {
                case '{' -> objek();
                case '[' -> larik();
                case '"' -> string();
                case 't' -> {
                    harap("true");
                    yield Boolean.TRUE;
                }
                case 'f' -> {
                    harap("false");
                    yield Boolean.FALSE;
                }
                case 'n' -> {
                    harap("null");
                    yield null;
                }
                default -> angka();
            };
        }

        private Map<String, Object> objek() {
            ambil();
            lewatiSpasi();
            Map<String, Object> hasil = new LinkedHashMap<>();
            if (intip() == '}') {
                ambil();
                return hasil;
            }
            while (true) {
                lewatiSpasi();
                String kunci = string();
                lewatiSpasi();
                if (ambil() != ':') {
                    throw new IllegalArgumentException("JSON tidak valid, mengharapkan ':'");
                }
                hasil.put(kunci, nilai());
                lewatiSpasi();
                char pemisah = ambil();
                if (pemisah == '}') {
                    return hasil;
                }
                if (pemisah != ',') {
                    throw new IllegalArgumentException("JSON tidak valid, mengharapkan ',' atau '}'");
                }
            }
        }

        private List<Object> larik() {
            ambil();
            lewatiSpasi();
            List<Object> hasil = new ArrayList<>();
            if (intip() == ']') {
                ambil();
                return hasil;
            }
            while (true) {
                hasil.add(nilai());
                lewatiSpasi();
                char pemisah = ambil();
                if (pemisah == ']') {
                    return hasil;
                }
                if (pemisah != ',') {
                    throw new IllegalArgumentException("JSON tidak valid, mengharapkan ',' atau ']'");
                }
            }
        }

        private String string() {
            if (ambil() != '"') {
                throw new IllegalArgumentException("JSON tidak valid, mengharapkan string");
            }
            StringBuilder hasil = new StringBuilder();
            while (true) {
                char c = ambil();
                if (c == '"') {
                    return hasil.toString();
                }
                if (c != '\\') {
                    hasil.append(c);
                    continue;
                }
                char e = ambil();
                switch (e) {
                    case '"', '\\', '/' -> hasil.append(e);
                    case 'b' -> hasil.append('\b');
                    case 'f' -> hasil.append('\f');
                    case 'n' -> hasil.append('\n');
                    case 'r' -> hasil.append('\r');
                    case 't' -> hasil.append('\t');
                    case 'u' -> {
                        int kode = 0;
                        for (int i = 0; i < 4; i++) {
                            kode = kode * 16 + Character.digit(ambil(), 16);
                        }
                        hasil.append((char) kode);
                    }
                    default -> throw new IllegalArgumentException("Escape JSON tidak dikenal: " + e);
                }
            }
        }

        private Object angka() {
            int awal = posisi;
            if (intip() == '-') {
                ambil();
            }
            while (!selesai()) {
                char c = teks.charAt(posisi);
                if (Character.isDigit(c) || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                    posisi++;
                } else {
                    break;
                }
            }
            String kata = teks.substring(awal, posisi);
            if (kata.contains(".") || kata.contains("e") || kata.contains("E")) {
                return Double.parseDouble(kata);
            }
            return Long.parseLong(kata);
        }
    }
}

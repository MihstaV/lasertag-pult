package ru.ltclub.pult;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Одна ИК-команда.
 * MILES — лазертаг (MilesTag 2): байты сообщения и сколько бит передавать, частота из настроек.
 * NEC — бытовые пульты (RGB-ленты и т.п.): 32-битный код, 38 кГц.
 */
final class LtCommand {
    static final int MILES = 0;
    static final int NEC = 1;

    final String title;
    final int icon;
    final byte[] code;
    final int bits;
    final int proto;

    LtCommand(String title, int icon, int... bytes) {
        this.title = title;
        this.icon = icon;
        this.code = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) code[i] = (byte) bytes[i];
        this.bits = bytes.length * 8;
        this.proto = MILES;
    }

    LtCommand(String title, byte[] code, int bits) {
        this(title, code, bits, MILES);
    }

    private LtCommand(String title, byte[] code, int bits, int proto) {
        this.title = title;
        this.icon = 0;
        this.code = code;
        this.bits = bits;
        this.proto = proto;
    }

    /** Код NEC в привычной записи (например 0x00F700FF), передаётся старшим битом вперёд. */
    static LtCommand nec(String title, long value) {
        byte[] b = {(byte) (value >> 24), (byte) (value >> 16), (byte) (value >> 8), (byte) value};
        return new LtCommand(title, b, 32, NEC);
    }

    String hex() {
        if (proto == NEC) return "NEC " + hex(code).replace(" ", "");
        String h = hex(code);
        return bits == code.length * 8 ? h : h + " /" + bits + "б";
    }

    JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("t", title);
        o.put("c", hex(code));
        o.put("b", bits);
        o.put("p", proto);
        return o;
    }

    static LtCommand fromJson(JSONObject o) {
        byte[] c = parseHex(o.optString("c", ""));
        if (c == null) return null;
        int bits = o.optInt("b", c.length * 8);
        int proto = o.optInt("p", MILES);
        return new LtCommand(o.optString("t", "Команда"), c, bits, proto);
    }

    static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < b.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(String.format("%02X", b[i] & 0xFF));
        }
        return sb.toString();
    }

    /** "83 05 E8" / "8305e8" -> байты; null при ошибке. */
    static byte[] parseHex(String s) {
        String t = s.replaceAll("(?i)0x", "").replaceAll("[^0-9A-Fa-f]", "");
        if (t.isEmpty() || t.length() % 2 != 0 || t.length() > 32) return null;
        byte[] b = new byte[t.length() / 2];
        for (int i = 0; i < b.length; i++) {
            b[i] = (byte) Integer.parseInt(t.substring(i * 2, i * 2 + 2), 16);
        }
        return b;
    }
}

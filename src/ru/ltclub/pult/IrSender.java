package ru.ltclub.pult;

import android.content.Context;
import android.hardware.ConsumerIrManager;

/**
 * Кодирование MilesTag 2 и отправка через ИК-передатчик телефона.
 * Заголовок: импульс 2400 мкс; бит "1" = 1200 мкс, бит "0" = 600 мкс;
 * после заголовка и каждого бита — пауза 600 мкс. Старший бит первым.
 */
final class IrSender {
    static final int HEADER = 2400;
    static final int ONE = 1200;
    static final int ZERO = 600;
    static final int SPACE = 600;

    private final ConsumerIrManager ir;

    IrSender(Context ctx) {
        ir = (ConsumerIrManager) ctx.getSystemService(Context.CONSUMER_IR_SERVICE);
    }

    boolean available() {
        try {
            return ir != null && ir.hasIrEmitter();
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** null — частота подходит (или телефон не сообщает диапазоны), иначе текст с поддерживаемыми диапазонами. */
    String frequencyProblem(int freq) {
        if (ir == null) return null;
        ConsumerIrManager.CarrierFrequencyRange[] ranges;
        try {
            ranges = ir.getCarrierFrequencies();
        } catch (RuntimeException e) {
            return null;
        }
        if (ranges == null || ranges.length == 0) return null;
        StringBuilder sb = new StringBuilder();
        for (ConsumerIrManager.CarrierFrequencyRange r : ranges) {
            if (freq >= r.getMinFrequency() && freq <= r.getMaxFrequency()) return null;
            if (sb.length() > 0) sb.append(", ");
            sb.append(r.getMinFrequency() / 1000).append('–').append(r.getMaxFrequency() / 1000).append(" кГц");
        }
        return "Телефон поддерживает: " + sb;
    }

    /** Чередование импульс/пауза в микросекундах, начиная с импульса; передаются первые bits бит. */
    static int[] pattern(byte[] data, int bits) {
        int[] p = new int[2 + bits * 2 - 1]; // последняя пауза не нужна
        int k = 0;
        p[k++] = HEADER;
        p[k++] = SPACE;
        for (int i = 0; i < bits; i++) {
            boolean one = ((data[i / 8] >> (7 - (i % 8))) & 1) != 0;
            p[k++] = one ? ONE : ZERO;
            if (i < bits - 1) p[k++] = SPACE;
        }
        return p;
    }

    // NEC (бытовые пульты): 9 мс импульс + 4,5 мс пауза, бит = 562 мкс импульс + пауза 562 ("0") или 1687 ("1").
    static final int NEC_FREQ = 38000;

    static int[] necPattern(byte[] data) {
        int bits = data.length * 8;
        int[] p = new int[2 + bits * 2 + 1];
        int k = 0;
        p[k++] = 9000;
        p[k++] = 4500;
        for (int i = 0; i < bits; i++) {
            boolean one = ((data[i / 8] >> (7 - (i % 8))) & 1) != 0;
            p[k++] = 562;
            p[k++] = one ? 1687 : 562;
        }
        p[k] = 562; // стоп-импульс
        return p;
    }

    /** Возвращает частоту, на которой реально ушла команда. */
    int transmit(int milesFreq, LtCommand cmd) {
        if (cmd.proto == LtCommand.NEC) {
            ir.transmit(NEC_FREQ, necPattern(cmd.code));
            return NEC_FREQ;
        }
        ir.transmit(milesFreq, pattern(cmd.code, cmd.bits));
        return milesFreq;
    }
}

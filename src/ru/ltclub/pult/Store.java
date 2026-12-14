package ru.ltclub.pult;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Всё, что пользователь настраивает: пресеты, паки, выстрел, повтор, свёрнутые блоки. */
final class Store {
    static final class Preset {
        int number;
        String name;

        Preset(int number, String name) {
            this.number = number;
            this.name = name;
        }

        LtCommand cmd() {
            return Commands.preset(number, name);
        }
    }

    static final class Pack {
        String name;
        int gapMs;
        final List<LtCommand> steps = new ArrayList<>();

        Pack(String name, int gapMs) {
            this.name = name;
            this.gapMs = gapMs;
        }
    }

    static final String[] DEFAULT_PRESETS = {
            "Штурмовик", "Снайпер", "Пулемётчик", "Медик", "Разведчик", "Терминатор", "Зомби",
            "Последний герой", "Босс", "Босс2", "подс вкл", "подс выкл", "авторелод", "авто выкл",
            "125", "+магазины", "+ броня", "- броня", "+боезапас", "одиночный", "автоогонь",
            "пулемёт", "безлимит", "Дробовик", "100 хп", "100 дамаг"
    };

    static final int DEFAULT_GAP_MS = 600;

    private static Store instance;
    private final SharedPreferences p;

    static synchronized Store get(Context c) {
        if (instance == null) instance = new Store(c.getApplicationContext());
        return instance;
    }

    private Store(Context app) {
        p = app.getSharedPreferences("pult", Context.MODE_PRIVATE);
    }

    // ---------- пресеты ----------

    List<Preset> presets() {
        List<Preset> list = new ArrayList<>();
        String s = p.getString("presets", null);
        if (s == null) {
            for (int i = 0; i < DEFAULT_PRESETS.length; i++) list.add(new Preset(i + 1, DEFAULT_PRESETS[i]));
            return list;
        }
        try {
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                list.add(new Preset(o.getInt("n"), o.getString("name")));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    void savePresets(List<Preset> list) {
        Collections.sort(list, (a, b) -> Integer.compare(a.number, b.number));
        JSONArray a = new JSONArray();
        try {
            for (Preset pr : list) {
                JSONObject o = new JSONObject();
                o.put("n", pr.number);
                o.put("name", pr.name);
                a.put(o);
            }
        } catch (JSONException ignored) {
        }
        p.edit().putString("presets", a.toString()).apply();
    }

    LtCommand presetCmd(int number) {
        for (Preset pr : presets()) if (pr.number == number) return pr.cmd();
        return Commands.preset(number, "");
    }

    // ---------- паки ----------

    List<Pack> packs() {
        List<Pack> list = new ArrayList<>();
        String s = p.getString("packs", null);
        if (s == null) {
            list.add(defaultStartPack());
            return list;
        }
        try {
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Pack pk = new Pack(o.optString("name", "Пак"), o.optInt("gap", DEFAULT_GAP_MS));
                JSONArray st = o.optJSONArray("steps");
                if (st != null) {
                    for (int j = 0; j < st.length(); j++) {
                        LtCommand c = LtCommand.fromJson(st.getJSONObject(j));
                        if (c != null) pk.steps.add(c);
                    }
                }
                list.add(pk);
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    void savePacks(List<Pack> list) {
        JSONArray a = new JSONArray();
        try {
            for (Pack pk : list) {
                JSONObject o = new JSONObject();
                o.put("name", pk.name);
                o.put("gap", pk.gapMs);
                JSONArray st = new JSONArray();
                for (LtCommand c : pk.steps) st.put(c.toJson());
                o.put("steps", st);
                a.put(o);
            }
        } catch (JSONException ignored) {
        }
        p.edit().putString("packs", a.toString()).apply();
    }

    private Pack defaultStartPack() {
        Pack pk = new Pack("Стартовая настройка", DEFAULT_GAP_MS);
        pk.steps.add(new LtCommand("Очистить статистику", 0, 0x83, 0x14, 0xE8));
        pk.steps.add(presetCmd(1));
        pk.steps.add(Commands.TEAMS.get(2).cmd);
        pk.steps.add(new LtCommand("Огонь по своим: выкл", 0, 0xC4, 0x00, 0xC4));
        pk.steps.add(Commands.power(5));
        pk.steps.add(presetCmd(14));
        return pk;
    }

    // ---------- выстрел ----------

    int shotId() { return p.getInt("shot_id", 1); }
    int shotTeam() { return p.getInt("shot_team", 0); }
    int shotDamage() { return p.getInt("shot_dmg", 9); }

    void setShot(int id, int team, int damageIndex) {
        p.edit().putInt("shot_id", id).putInt("shot_team", team).putInt("shot_dmg", damageIndex).apply();
    }

    LtCommand shotCmd() {
        return Commands.shot(shotId(), shotTeam(), shotDamage());
    }

    // ---------- числа (радиация, аномалия и т.п.) ----------

    int getInt(String key, int def) { return p.getInt(key, def); }
    void putInt(String key, int v) { p.edit().putInt(key, v).apply(); }

    // ---------- повторяющийся сигнал ----------

    LtCommand repeatCmd() {
        String s = p.getString("rep_cmd", null);
        if (s != null) {
            try {
                LtCommand c = LtCommand.fromJson(new JSONObject(s));
                if (c != null) return c;
            } catch (JSONException ignored) {
            }
        }
        return Commands.anomaly(10);
    }

    void setRepeatCmd(LtCommand c) {
        try {
            p.edit().putString("rep_cmd", c.toJson().toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    // ---------- свёрнутые блоки ----------

    boolean expanded(String key) { return p.getBoolean("exp_" + key, false); }
    void setExpanded(String key, boolean v) { p.edit().putBoolean("exp_" + key, v).apply(); }
}

package com.myschedule.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class ScheduleStore {
    private static final String PREFS = "myschedule_data";
    private static final String KEY = "lessons";
    private ScheduleStore() {}

    public static class Lesson {
        public String subject, room, start, end;
        public int day;
        public Lesson(String s, String r, String a, String b, int d) { subject=s; room=r; start=a; end=b; day=d; }
        public int startMinutes() { return minutes(start); }
        public int endMinutes() { return minutes(end); }
    }

    public static List<Lesson> all(Context c) {
        List<Lesson> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(c.getSharedPreferences(PREFS,0).getString(KEY,"[]"));
            for (int i=0;i<a.length();i++) {
                JSONObject o=a.getJSONObject(i);
                out.add(new Lesson(o.optString("subject"),o.optString("room"),o.optString("start"),o.optString("end"),o.optInt("day",2)));
            }
        } catch(Exception ignored) {}
        return out;
    }
    public static void save(Context c, List<Lesson> lessons) {
        Collections.sort(lessons, Comparator.comparingInt((Lesson l)->l.day).thenComparingInt(Lesson::startMinutes));
        JSONArray a=new JSONArray();
        for(Lesson l:lessons) try { JSONObject o=new JSONObject(); o.put("subject",l.subject);o.put("room",l.room);o.put("start",l.start);o.put("end",l.end);o.put("day",l.day);a.put(o); } catch(Exception ignored) {}
        c.getSharedPreferences(PREFS,0).edit().putString(KEY,a.toString()).apply();
        ScheduleWidgetProvider.refreshAll(c);
    }
    public static int minutes(String t) { try { String[] p=t.split(":"); return Integer.parseInt(p[0])*60+Integer.parseInt(p[1]); } catch(Exception e){return 0;} }
    public static String dayName(int d) { String[] names={"","Воскресенье","Понедельник","Вторник","Среда","Четверг","Пятница","Суббота"}; return d>=1&&d<=7?names[d]:""; }
}

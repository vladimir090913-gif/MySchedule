package com.myschedule.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    private static final String PREFS = "myschedule_settings";
    private static final String CLASS_KEY = "selected_class";

    private final String[] days = {
        "Воскресенье", "Понедельник", "Вторник",
        "Среда", "Четверг", "Пятница", "Суббота"
    };

    private final String[] letters = {"А","Б","В","Г","Д","Е"};

    private int selectedDay;
    private String selectedClass = "";
    private LinearLayout list;
    private TextView todaySummary;

    private final int bg = Color.rgb(9,9,13);
    private final int card = Color.rgb(24,24,31);
    private final int muted = Color.rgb(161,161,170);
    private final int purple = Color.rgb(196,181,253);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        selectedDay = Calendar.getInstance()
            .get(Calendar.DAY_OF_WEEK);

        selectedClass = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(CLASS_KEY, "");

        if (selectedClass.isEmpty()) showClassPicker(true);
        else build();
    }

    private int dp(int v) {
        return (int)(v * getResources()
            .getDisplayMetrics().density + .5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return t;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private Button makeButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.BLACK);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(shape(purple,16));
        return b;
    }

    private void showClassPicker(boolean firstTime) {
        LinearLayout box = vertical();
        box.setPadding(dp(12),dp(12),dp(12),dp(4));

        String[] grades = {
            "1","2","3","4","5","6",
            "7","8","9","10","11"
        };

        Spinner grade = new Spinner(this);
        grade.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            grades
        ));

        Spinner letter = new Spinner(this);
        letter.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            letters
        ));

        box.addView(text("Класс",16,Color.WHITE,true));
        box.addView(grade);

        box.addView(text("Буква",16,Color.WHITE,true));
        box.addView(letter);

        if (!selectedClass.isEmpty()) {
            try {
                int n = Integer.parseInt(
                    selectedClass.substring(0,
                        selectedClass.length()-1)
                );

                grade.setSelection(n-1);

                String l = selectedClass.substring(
                    selectedClass.length()-1
                );

                for (int i=0;i<letters.length;i++) {
                    if (letters[i].equals(l)) {
                        letter.setSelection(i);
                    }
                }
            } catch(Exception ignored) {}
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Выбери класс")
            .setView(box)
            .setCancelable(!firstTime)
            .setPositiveButton("Сохранить",null)
            .setNegativeButton(firstTime ? null : "Отмена",null)
            .create();

        dialog.setOnShowListener(v ->
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {

                    selectedClass =
                        grades[grade.getSelectedItemPosition()]
                        + letters[letter.getSelectedItemPosition()];

                    getSharedPreferences(PREFS,MODE_PRIVATE)
                        .edit()
                        .putString(CLASS_KEY,selectedClass)
                        .apply();

                    dialog.dismiss();
                    build();
                })
        );

        dialog.show();
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);

        LinearLayout root = vertical();
        root.setPadding(dp(20),dp(26),dp(20),dp(24));

        scroll.addView(root);
        setContentView(scroll);

        root.addView(text("МОЁ РАСПИСАНИЕ ✦",12,purple,true));

        TextView title = text(
            "Моё расписание",30,Color.WHITE,true
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);

        p.topMargin = dp(8);
        root.addView(title,p);

        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(14);

        root.addView(
            text("Мой класс: "+selectedClass,17,purple,true),
            p
        );

        Button change = makeButton("Изменить класс");

        p = new LinearLayout.LayoutParams(-1,dp(48));
        p.topMargin = dp(8);

        root.addView(change,p);

        change.setOnClickListener(v -> showClassPicker(false));

        LinearLayout hero = vertical();
        hero.setPadding(dp(18),dp(17),dp(18),dp(17));
        hero.setBackground(shape(card,22));

        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(24);

        root.addView(hero,p);

        hero.addView(text("СЕГОДНЯ",10,muted,true));

        todaySummary = text("",23,Color.WHITE,true);

        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(8);

        hero.addView(todaySummary,p);
        updateTodaySummary();

        TextView section = text(
            "Моё расписание по дням",20,Color.WHITE,true
        );

        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(28);

        root.addView(section,p);

        Spinner spinner = new Spinner(this);

        spinner.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            days
        ));

        spinner.setSelection(selectedDay-1);
        spinner.setBackground(shape(card,14));

        p = new LinearLayout.LayoutParams(-1,dp(50));
        p.topMargin = dp(12);

        root.addView(spinner,p);

        list = vertical();

        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(12);

        root.addView(list,p);

        spinner.setOnItemSelectedListener(
            new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(
                    AdapterView<?> a, View v, int pos, long id
                ) {
                    selectedDay = pos+1;
                    renderLessons();
                }

                public void onNothingSelected(AdapterView<?> a) {}
            }
        );

        Button add = makeButton("＋ Добавить урок");

        p = new LinearLayout.LayoutParams(-1,dp(54));
        p.topMargin = dp(18);

        root.addView(add,p);

        add.setOnClickListener(v -> addLesson());

        Button clear = makeButton("Очистить расписание дня");

        p = new LinearLayout.LayoutParams(-1,dp(50));
        p.topMargin = dp(10);

        root.addView(clear,p);

        clear.setOnClickListener(v -> clearDay());

        root.addView(text(
            "Нажми и удерживай урок, чтобы удалить его.",
            12,muted,false
        ));

        renderLessons();
    }

    private void renderLessons() {
        if (list == null) return;

        list.removeAllViews();

        List<ScheduleStore.Lesson> all =
            ScheduleStore.all(this);

        List<ScheduleStore.Lesson> dayLessons =
            new ArrayList<>();

        for (ScheduleStore.Lesson l : all) {
            if (l.day == selectedDay) {
                dayLessons.add(l);
            }
        }

        Collections.sort(dayLessons,
            (a,b) -> Integer.compare(
                ScheduleStore.minutes(a.start),
                ScheduleStore.minutes(b.start)
            )
        );

        if (dayLessons.isEmpty()) {
            TextView empty = text(
                "Пока нет уроков. Добавь первый урок 🙂",
                14,muted,false
            );

            empty.setPadding(dp(6),dp(18),dp(6),dp(18));
            list.addView(empty);
            return;
        }

        for (ScheduleStore.Lesson lesson : dayLessons) {

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(15),dp(13),dp(15),dp(13));
            row.setBackground(shape(card,17));

            LinearLayout.LayoutParams rp =
                new LinearLayout.LayoutParams(-1,-2);

            rp.bottomMargin = dp(9);
            list.addView(row,rp);

            LinearLayout times = vertical();

            row.addView(times,
                new LinearLayout.LayoutParams(dp(88),-2));

            times.addView(text(
                lesson.start,16,Color.WHITE,true
            ));

            times.addView(text(
                lesson.end,12,muted,false
            ));

            View line = new View(this);
            line.setBackgroundColor(purple);

            row.addView(line,
                new LinearLayout.LayoutParams(dp(3),dp(42)));

            LinearLayout info = vertical();
            info.setPadding(dp(12),0,0,0);

            row.addView(info,
                new LinearLayout.LayoutParams(0,-2,1));

            info.addView(text(
                lesson.subject,16,Color.WHITE,true
            ));

            row.setOnLongClickListener(v -> {

                new AlertDialog.Builder(this)
                    .setTitle("Удалить урок?")
                    .setMessage(lesson.subject)
                    .setNegativeButton("Отмена",null)
                    .setPositiveButton("Удалить",(d,w) -> {

                        List<ScheduleStore.Lesson> x =
                            ScheduleStore.all(this);

                        x.remove(lesson);
                        ScheduleStore.save(this,x);

                        renderLessons();
                        updateTodaySummary();
                    })
                    .show();

                return true;
            });
        }
    }

    private void addLesson() {
        LinearLayout box = vertical();
        box.setPadding(dp(8),dp(8),dp(8),0);

        EditText subject = field("Название предмета");
        box.addView(subject);

        LinearLayout times = new LinearLayout(this);
        times.setOrientation(LinearLayout.HORIZONTAL);

        box.addView(times);

        Button start = smallButton("Начало: 08:30");
        Button end = smallButton("Конец: 09:15");

        times.addView(start,
            new LinearLayout.LayoutParams(0,dp(48),1));

        times.addView(end,
            new LinearLayout.LayoutParams(0,dp(48),1));

        final String[] a = {"08:30"};
        final String[] b = {"09:15"};

        start.setOnClickListener(v ->
            pickTime(a,start,"Начало"));

        end.setOnClickListener(v ->
            pickTime(b,end,"Конец"));

        new AlertDialog.Builder(this)
            .setTitle("Новый урок · "+days[selectedDay-1])
            .setView(box)
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Сохранить",(d,w) -> {

                String s = subject.getText().toString().trim();

                if (s.isEmpty()) {
                    Toast.makeText(this,
                        "Введи название предмета",
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                if (ScheduleStore.minutes(b[0]) <=
                    ScheduleStore.minutes(a[0])) {

                    Toast.makeText(this,
                        "Проверь время урока",
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                List<ScheduleStore.Lesson> x =
                    ScheduleStore.all(this);

                x.add(new ScheduleStore.Lesson(
                    s,"",a[0],b[0],selectedDay
                ));

                ScheduleStore.save(this,x);

                renderLessons();
                updateTodaySummary();

                Toast.makeText(this,
                    "Урок сохранён!",
                    Toast.LENGTH_SHORT).show();
            })
            .show();
    }

    private void clearDay() {
        new AlertDialog.Builder(this)
            .setTitle("Очистить день?")
            .setMessage("Все уроки этого дня будут удалены.")
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Удалить",(d,w) -> {

                List<ScheduleStore.Lesson> x =
                    ScheduleStore.all(this);

                Iterator<ScheduleStore.Lesson> it = x.iterator();

                while (it.hasNext()) {
                    if (it.next().day == selectedDay) {
                        it.remove();
                    }
                }

                ScheduleStore.save(this,x);

                renderLessons();
                updateTodaySummary();
            })
            .show();
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);

        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(muted);
        e.setHint(hint);
        e.setPadding(dp(12),0,dp(12),0);
        e.setBackground(shape(card,12));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(50));

        p.bottomMargin = dp(10);
        e.setLayoutParams(p);

        return e;
    }

    private Button smallButton(String s) {
        Button b = new Button(this);

        b.setText(s);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackground(shape(card,12));

        return b;
    }

    private void pickTime(
        String[] value, Button button, String label
    ) {
        Calendar c = Calendar.getInstance();

        new TimePickerDialog(this,(v,h,m) -> {

            value[0] = String.format(
                Locale.US,"%02d:%02d",h,m
            );

            button.setText(label+": "+value[0]);

        },
        c.get(Calendar.HOUR_OF_DAY),
        c.get(Calendar.MINUTE),
        true).show();
    }

    private void updateTodaySummary() {
        if (todaySummary == null) return;

        int day = Calendar.getInstance()
            .get(Calendar.DAY_OF_WEEK);

        int count = 0;

        for (ScheduleStore.Lesson l :
            ScheduleStore.all(this)) {

            if (l.day == day) count++;
        }

        todaySummary.setText(
            count == 0
            ? "Сегодня без уроков"
            : count+" урок(ов) сегодня"
        );
    }
}
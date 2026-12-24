package com.myschedule.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.googlecode.tesseract.android.TessBaseAPI;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int PICK_TIMETABLE = 101;
    private static final int PICK_BELLS = 102;

    private static final String PREFS = "myschedule_settings";
    private static final String CLASS_KEY = "selected_class";

    private final String[] days = {
        "Воскресенье", "Понедельник", "Вторник",
        "Среда", "Четверг", "Пятница", "Суббота"
    };

    private final String[] letters = {"А", "Б", "В", "Г", "Д", "Е"};

    private int selectedDay;
    private String selectedClass = "7В";

    private LinearLayout list;
    private TextView todaySummary;
    private TextView classLabel;

    private Uri timetableUri;
    private Uri bellsUri;

    private int bg = Color.rgb(9, 9, 13);
    private int card = Color.rgb(24, 24, 31);
    private int muted = Color.rgb(161, 161, 170);
    private int purple = Color.rgb(196, 181, 253);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        selectedDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);

        SharedPreferences prefs =
            getSharedPreferences(PREFS, MODE_PRIVATE);

        selectedClass = prefs.getString(CLASS_KEY, "");

        if (selectedClass.isEmpty()) {
            showClassPicker(true);
        } else {
            build();
        }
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

    private void showClassPicker(boolean firstTime) {
        LinearLayout box = vertical();
        box.setPadding(dp(12), dp(12), dp(12), dp(4));

        TextView label1 = text("Выбери класс", 16, Color.WHITE, true);
        box.addView(label1);

        Spinner gradeSpinner = new Spinner(this);

        String[] grades = {
            "1", "2", "3", "4", "5", "6",
            "7", "8", "9", "10", "11"
        };

        ArrayAdapter<String> gradeAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            grades
        );

        gradeSpinner.setAdapter(gradeAdapter);

        TextView label2 = text("Выбери букву", 16, Color.WHITE, true);
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(18);
        box.addView(label2, lp);

        Spinner letterSpinner = new Spinner(this);

        ArrayAdapter<String> letterAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            letters
        );

        letterSpinner.setAdapter(letterAdapter);

        box.addView(gradeSpinner);
        box.addView(letterSpinner);

        if (!selectedClass.isEmpty()) {
            try {
                int grade = Integer.parseInt(
                    selectedClass.substring(0, selectedClass.length() - 1)
                );
                String letter = selectedClass.substring(
                    selectedClass.length() - 1
                );

                gradeSpinner.setSelection(grade - 1);

                for (int i = 0; i < letters.length; i++) {
                    if (letters[i].equals(letter)) {
                        letterSpinner.setSelection(i);
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(firstTime ? "Добро пожаловать!" : "Изменить класс")
            .setMessage("Укажи свой класс:")
            .setView(box)
            .setCancelable(!firstTime)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton(firstTime ? null : "Отмена", null)
            .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    selectedClass =
                        grades[gradeSpinner.getSelectedItemPosition()] +
                        letters[letterSpinner.getSelectedItemPosition()];

                    getSharedPreferences(PREFS, MODE_PRIVATE)
                        .edit()
                        .putString(CLASS_KEY, selectedClass)
                        .apply();

                    dialog.dismiss();
                    build();
                });
        });

        dialog.show();
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);

        LinearLayout root = vertical();
        root.setPadding(dp(20), dp(26), dp(20), dp(24));

        scroll.addView(root);
        setContentView(scroll);

        root.addView(text("МОЁ РАСПИСАНИЕ ✦", 12, purple, true));

        TextView title = text(
            "Моё расписание", 30, Color.WHITE, true
        );

        LinearLayout.LayoutParams tp =
            new LinearLayout.LayoutParams(-1, -2);

        tp.topMargin = dp(8);
        root.addView(title, tp);

        classLabel = text(
            "Мой класс: " + selectedClass,
            17, purple, true
        );

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(14);
        root.addView(classLabel, tp);

        Button changeClass = makeButton("Изменить класс");
        tp = new LinearLayout.LayoutParams(-1, dp(48));
        tp.topMargin = dp(8);
        root.addView(changeClass, tp);

        changeClass.setOnClickListener(v -> showClassPicker(false));

        TextView hint = text(
            "Уроки, кабинеты и время — всё в одном месте.",
            14, muted, false
        );

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(12);
        root.addView(hint, tp);

        LinearLayout hero = vertical();
        hero.setPadding(dp(18), dp(17), dp(18), dp(17));
        hero.setBackground(shape(card, 22));

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(24);
        root.addView(hero, tp);

        hero.addView(text("СЕГОДНЯ", 10, muted, true));

        todaySummary = text("", 23, Color.WHITE, true);

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(8);
        hero.addView(todaySummary, tp);

        updateTodaySummary();

        TextView section = text(
            "Импорт по фотографиям", 20, Color.WHITE, true
        );

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(26);
        root.addView(section, tp);

        TextView importHint = text(
            "Выбери фото расписания уроков и фото звонков.",
            13, muted, false
        );

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(7);
        root.addView(importHint, tp);

        Button timetableButton =
            makeButton("📷 Выбрать расписание уроков");

        tp = new LinearLayout.LayoutParams(-1, dp(54));
        tp.topMargin = dp(14);
        root.addView(timetableButton, tp);

        timetableButton.setOnClickListener(
            v -> pickImage(PICK_TIMETABLE)
        );

        Button bellsButton =
            makeButton("🔔 Выбрать расписание звонков");

        tp = new LinearLayout.LayoutParams(-1, dp(54));
        tp.topMargin = dp(9);
        root.addView(bellsButton, tp);

        bellsButton.setOnClickListener(
            v -> pickImage(PICK_BELLS)
        );

        Button recognizeButton =
            makeButton("✨ Распознать обе фотографии");

        tp = new LinearLayout.LayoutParams(-1, dp(54));
        tp.topMargin = dp(9);
        root.addView(recognizeButton, tp);

        recognizeButton.setOnClickListener(v -> recognizeBoth());

        TextView section2 = text(
            "Расписание по дням", 20, Color.WHITE, true
        );

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(28);
        root.addView(section2, tp);

        Spinner spinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            days
        );

        spinner.setAdapter(adapter);
        spinner.setSelection(selectedDay - 1);
        spinner.setBackground(shape(card, 14));

        tp = new LinearLayout.LayoutParams(-1, dp(50));
        tp.topMargin = dp(12);
        root.addView(spinner, tp);

        spinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onItemSelected(
                    android.widget.AdapterView<?> p,
                    View v, int pos, long id
                ) {
                    selectedDay = pos + 1;
                    renderLessons();
                }

                public void onNothingSelected(
                    android.widget.AdapterView<?> p
                ) {}
            }
        );

        list = vertical();

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(12);
        root.addView(list, tp);

        Button add = makeButton("＋ Добавить урок");

        tp = new LinearLayout.LayoutParams(-1, dp(54));
        tp.topMargin = dp(18);
        root.addView(add, tp);

        add.setOnClickListener(v -> addLesson());

        TextView foot = text(
            "Нажми и удерживай урок, чтобы удалить его. " +
            "Виджет обновляется автоматически.",
            12, muted, false
        );

        tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(18);
        root.addView(foot, tp);

        renderLessons();
    }

    private Button makeButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.BLACK);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(shape(purple, 16));
        return b;
    }

    private void pickImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null ||
            data.getData() == null) return;

        if (requestCode == PICK_TIMETABLE) {
            timetableUri = data.getData();
            Toast.makeText(
                this, "Фото расписания выбрано",
                Toast.LENGTH_SHORT
            ).show();
        } else if (requestCode == PICK_BELLS) {
            bellsUri = data.getData();
            Toast.makeText(
                this, "Фото звонков выбрано",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void recognizeBoth() {
        if (timetableUri == null || bellsUri == null) {
            Toast.makeText(
                this, "Сначала выбери обе фотографии",
                Toast.LENGTH_LONG
            ).show();
            return;
        }

        Toast.makeText(
            this, "Распознаю фотографии…",
            Toast.LENGTH_LONG
        ).show();

        new Thread(() -> {
            String timetableText = recognizeImage(timetableUri);
            String bellsText = recognizeImage(bellsUri);

            runOnUiThread(() -> {
                if (timetableText == null || bellsText == null) {
                    new AlertDialog.Builder(this)
                        .setTitle("Не удалось распознать")
                        .setMessage(
                            "Проверь фотографии и русский OCR."
                        )
                        .setPositiveButton("Понятно", null)
                        .show();
                    return;
                }

                showRecognizedText(timetableText, bellsText);
            });
        }).start();
    }

    private String recognizeImage(Uri uri) {
        TessBaseAPI tess = null;
        Bitmap bitmap = null;

        try {
            File base = new File(getFilesDir(), "tesseract");
            File tessdata = new File(base, "tessdata");

            if (!tessdata.exists() && !tessdata.mkdirs()) {
                return null;
            }

            File trainedData =
                new File(tessdata, "rus.traineddata");

            if (!trainedData.exists()) {
                try (
                    InputStream input =
                        getAssets().open("tessdata/rus.traineddata");
                    FileOutputStream output =
                        new FileOutputStream(trainedData)
                ) {
                    byte[] buffer = new byte[8192];
                    int count;

                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                    }
                }
            }

            try (
                InputStream input =
                    getContentResolver().openInputStream(uri)
            ) {
                bitmap = BitmapFactory.decodeStream(input);
            }

            if (bitmap == null) return null;

            tess = new TessBaseAPI();

            if (!tess.init(base.getAbsolutePath(), "rus")) {
                return null;
            }

            tess.setImage(bitmap);

            String result = tess.getUTF8Text();

            return result == null ? "" : result.trim();

        } catch (Exception e) {
            return null;
        } finally {
            if (tess != null) {
                try {
                    tess.recycle();
                } catch (Exception ignored) {}
            }

            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
    }

    private void showRecognizedText(
        String timetable, String bells
    ) {
        String result =
            "КЛАСС: " + selectedClass +
            "\n\nРАСПИСАНИЕ УРОКОВ\n\n" +
            (timetable.isEmpty() ? "Текст не найден" : timetable) +
            "\n\n\nРАСПИСАНИЕ ЗВОНКОВ\n\n" +
            (bells.isEmpty() ? "Текст не найден" : bells);

        ScrollView scroll = new ScrollView(this);

        TextView content = text(
            result, 14, Color.WHITE, false
        );

        content.setPadding(dp(16), dp(12), dp(16), dp(12));
        scroll.addView(content);

        new AlertDialog.Builder(this)
            .setTitle("Результат распознавания")
            .setView(scroll)
            .setPositiveButton("Понятно", null)
            .show();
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

        if (dayLessons.isEmpty()) {
            TextView empty = text(
                "Пока пусто. Добавь сюда свои уроки 🙂",
                14, muted, false
            );

            empty.setPadding(dp(6), dp(18), dp(6), dp(18));
            list.addView(empty);
            return;
        }

        for (ScheduleStore.Lesson lesson : dayLessons) {
            LinearLayout row = new LinearLayout(this);

            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(15), dp(13), dp(15), dp(13));
            row.setBackground(shape(card, 17));

            LinearLayout.LayoutParams rp =
                new LinearLayout.LayoutParams(-1, -2);

            rp.bottomMargin = dp(9);
            list.addView(row, rp);

            LinearLayout times = vertical();

            row.addView(
                times,
                new LinearLayout.LayoutParams(dp(88), -2)
            );

            times.addView(
                text(lesson.start, 16, Color.WHITE, true)
            );

            times.addView(
                text(lesson.end, 12, muted, false)
            );

            View line = new View(this);
            line.setBackgroundColor(purple);

            row.addView(
                line,
                new LinearLayout.LayoutParams(dp(3), dp(42))
            );

            LinearLayout info = vertical();
            info.setPadding(dp(12), 0, 0, 0);

            row.addView(
                info,
                new LinearLayout.LayoutParams(0, -2, 1)
            );

            info.addView(
                text(lesson.subject, 16, Color.WHITE, true)
            );

            info.addView(
                text(
                    "Кабинет: " +
                    (lesson.room.isEmpty() ? "—" : lesson.room),
                    12, muted, false
                )
            );

            row.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this)
                    .setTitle("Удалить урок?")
                    .setMessage(
                        lesson.subject + " · " + lesson.start
                    )
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Удалить", (d, w) -> {
                        List<ScheduleStore.Lesson> x =
                            ScheduleStore.all(this);

                        x.remove(lesson);
                        ScheduleStore.save(this, x);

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
        box.setPadding(dp(8), dp(8), dp(8), 0);

        EditText subject =
            field("Предмет (например, Математика)");

        EditText room =
            field("Кабинет (например, 214)");

        box.addView(subject);
        box.addView(room);

        LinearLayout times =
            new LinearLayout(this);

        times.setOrientation(LinearLayout.HORIZONTAL);
        box.addView(times);

        Button start = smallButton("Начало: 08:30");
        Button end = smallButton("Конец: 09:15");

        times.addView(
            start,
            new LinearLayout.LayoutParams(0, dp(48), 1)
        );

        times.addView(
            end,
            new LinearLayout.LayoutParams(0, dp(48), 1)
        );

        final String[] a = {"08:30"};
        final String[] b = {"09:15"};

        start.setOnClickListener(
            v -> pickTime(a, start, "Начало")
        );

        end.setOnClickListener(
            v -> pickTime(b, end, "Конец")
        );

        new AlertDialog.Builder(this)
            .setTitle(
                "Новый урок · " +
                ScheduleStore.dayName(selectedDay)
            )
            .setView(box)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", (d, w) -> {
                String s =
                    subject.getText().toString().trim();

                String r =
                    room.getText().toString().trim();

                if (s.isEmpty()) {
                    Toast.makeText(
                        this, "Введи название предмета",
                        Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                if (ScheduleStore.minutes(b[0]) <=
                    ScheduleStore.minutes(a[0])) {
                    Toast.makeText(
                        this,
                        "Время окончания должно быть позже начала",
                        Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                List<ScheduleStore.Lesson> x =
                    ScheduleStore.all(this);

                x.add(new ScheduleStore.Lesson(
                    s, r, a[0], b[0], selectedDay
                ));

                ScheduleStore.save(this, x);

                renderLessons();
                updateTodaySummary();

                Toast.makeText(
                    this, "Урок добавлен",
                    Toast.LENGTH_SHORT
                ).show();
            })
            .show();
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);

        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(muted);
        e.setHint(hint);
        e.setPadding(dp(12), 0, dp(12), 0);
        e.setBackground(shape(card, 12));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(50));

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
        b.setBackground(shape(card, 12));

        return b;
    }

    private void pickTime(
        String[] value, Button button, String label
    ) {
        Calendar c = Calendar.getInstance();

        new TimePickerDialog(
            this,
            (v, h, m) -> {
                value[0] =
                    String.format(Locale.US, "%02d:%02d", h, m);

                button.setText(label + ": " + value[0]);
            },
            c.get(Calendar.HOUR_OF_DAY),
            c.get(Calendar.MINUTE),
            true
        ).show();
    }

    private void updateTodaySummary() {
        if (todaySummary == null) return;

        int day =
            Calendar.getInstance().get(Calendar.DAY_OF_WEEK);

        int count = 0;

        for (ScheduleStore.Lesson l : ScheduleStore.all(this)) {
            if (l.day == day) count++;
        }

        todaySummary.setText(
            count == 0
                ? "Сегодня без уроков"
                : count + " урок(ов) сегодня"
        );
    }

    private int dp(int v) {
        return (int) (
            v * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
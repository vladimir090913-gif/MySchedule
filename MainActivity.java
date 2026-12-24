
package com.myschedule.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.googlecode.tesseract.android.TessBaseAPI;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int PICK_TIMETABLE = 101;
    private static final int PICK_BELLS = 102;
    private static final String PREFS = "myschedule_settings";
    private static final String CLASS_KEY = "selected_class";

    private final String[] days = {
        "Воскресенье", "Понедельник", "Вторник",
        "Среда", "Четверг", "Пятница", "Суббота"
    };
    private final String[] letters = {"А","Б","В","Г","Д","Е"};

    private int selectedDay;
    private String selectedClass = "7В";
    private LinearLayout list;
    private TextView todaySummary;
    private Uri timetableUri, bellsUri;

    private final int bg = Color.rgb(9,9,13);
    private final int card = Color.rgb(24,24,31);
    private final int muted = Color.rgb(161,161,170);
    private final int purple = Color.rgb(196,181,253);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        selectedDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        selectedClass = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(CLASS_KEY, "");
        if (selectedClass.isEmpty()) showClassPicker(true);
        else build();
    }

    private int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density + .5f);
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
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void showClassPicker(boolean firstTime) {
        LinearLayout box = vertical();
        box.setPadding(dp(12),dp(12),dp(12),dp(4));

        box.addView(text("Выбери класс",16,Color.WHITE,true));
        Spinner grade = new Spinner(this);
        String[] grades = {"1","2","3","4","5","6","7","8","9","10","11"};
        grade.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, grades));

        TextView label = text("Выбери букву",16,Color.WHITE,true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(18);
        box.addView(label,p);

        Spinner letter = new Spinner(this);
        letter.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, letters));
        box.addView(grade);
        box.addView(letter);

        if (!selectedClass.isEmpty()) {
            try {
                int n = Integer.parseInt(selectedClass.substring(
                    0, selectedClass.length()-1));
                grade.setSelection(n-1);
                String l = selectedClass.substring(selectedClass.length()-1);
                for (int i=0;i<letters.length;i++)
                    if (letters[i].equals(l)) letter.setSelection(i);
            } catch(Exception ignored) {}
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(firstTime ? "Добро пожаловать!" : "Изменить класс")
            .setMessage("Укажи свой класс:")
            .setView(box)
            .setCancelable(!firstTime)
            .setPositiveButton("Сохранить",null)
            .setNegativeButton(firstTime ? null : "Отмена",null)
            .create();

        dialog.setOnShowListener(v ->
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                selectedClass = grades[grade.getSelectedItemPosition()]
                    + letters[letter.getSelectedItemPosition()];
                getSharedPreferences(PREFS,MODE_PRIVATE).edit()
                    .putString(CLASS_KEY,selectedClass).apply();
                dialog.dismiss();
                build();
            }));
        dialog.show();
    }

    private Button makeButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.BLACK);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setBackground(shape(purple,16));
        return b;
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
        TextView title = text("Моё расписание",30,Color.WHITE,true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(8);
        root.addView(title,p);

        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(14);
        root.addView(text("Мой класс: "+selectedClass,17,purple,true),p);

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

        TextView section = text("Импорт по фотографиям",20,Color.WHITE,true);
        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(26);
        root.addView(section,p);
        root.addView(text("Выбери фото расписания уроков и фото звонков.",13,muted,false));

        Button timetable = makeButton("📷 Выбрать расписание уроков");
        p = new LinearLayout.LayoutParams(-1,dp(54));
        p.topMargin = dp(14);
        root.addView(timetable,p);
        timetable.setOnClickListener(v -> pickImage(PICK_TIMETABLE));

        Button bells = makeButton("🔔 Выбрать расписание звонков");
        p = new LinearLayout.LayoutParams(-1,dp(54));
        p.topMargin = dp(9);
        root.addView(bells,p);
        bells.setOnClickListener(v -> pickImage(PICK_BELLS));

        Button recognize = makeButton("✨ Распознать обе фотографии");
        p = new LinearLayout.LayoutParams(-1,dp(54));
        p.topMargin = dp(9);
        root.addView(recognize,p);
        recognize.setOnClickListener(v -> recognizeBoth());

        TextView section2 = text("Расписание по дням",20,Color.WHITE,true);
        p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(28);
        root.addView(section2,p);

        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<String>(
            this,android.R.layout.simple_spinner_dropdown_item,days));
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
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onItemSelected(android.widget.AdapterView<?> a,
                    View v,int pos,long id) {
                    selectedDay = pos+1;
                    renderLessons();
                }
                public void onNothingSelected(android.widget.AdapterView<?> a) {}
            });

        Button add = makeButton("＋ Добавить урок");
        p = new LinearLayout.LayoutParams(-1,dp(54));
        p.topMargin = dp(18);
        root.addView(add,p);
        add.setOnClickListener(v -> addLesson());

        root.addView(text("Удерживай урок, чтобы удалить его. Виджет обновляется автоматически.",
            12,muted,false));
        renderLessons();
    }

    private void pickImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent,requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode == PICK_TIMETABLE) {
            timetableUri = data.getData();
            getContentResolver().takePersistableUriPermission(
                timetableUri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Toast.makeText(this,"Фото расписания выбрано",Toast.LENGTH_SHORT).show();
        } else if (requestCode == PICK_BELLS) {
            bellsUri = data.getData();
            getContentResolver().takePersistableUriPermission(
                bellsUri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Toast.makeText(this,"Фото звонков выбрано",Toast.LENGTH_SHORT).show();
        }
    }

    private void recognizeBoth() {
        if (timetableUri == null || bellsUri == null) {
            Toast.makeText(this,"Сначала выбери обе фотографии",Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this,"Улучшаю фото и распознаю текст…",Toast.LENGTH_LONG).show();
        new Thread(() -> {
            String a = recognizeImage(timetableUri);
            String b = recognizeImage(bellsUri);
            runOnUiThread(() -> {
                if (a == null || b == null) {
                    new AlertDialog.Builder(this)
                        .setTitle("Ошибка распознавания")
                        .setMessage("Не удалось прочитать фото. Проверь, что файлы доступны.")
                        .setPositiveButton("Понятно",null).show();
                } else showRecognizedText(a,b);
            });
        }).start();
    }

    private Bitmap improveBitmap(Bitmap source) {
        int w = source.getWidth();
        int h = source.getHeight();

        float scale = Math.min(2.0f,
            Math.min(2400f / w, 3200f / h));

        if (scale < 1f) scale = 1f;

        int nw = Math.max(1, (int)(w * scale));
        int nh = Math.max(1, (int)(h * scale));

        Bitmap enlarged = Bitmap.createBitmap(
            nw, nh, Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(enlarged);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

        canvas.drawBitmap(source, null,
            new android.graphics.Rect(0, 0, nw, nh), paint);

        int[] pixels = new int[nw * nh];

        enlarged.getPixels(pixels, 0, nw, 0, 0, nw, nh);

        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i];

            int gray = (int)(
                Color.red(c) * 0.299 +
                Color.green(c) * 0.587 +
                Color.blue(c) * 0.114
            );

            gray = (int)Math.max(0,
                Math.min(255, (gray - 128) * 1.45f + 128));

            pixels[i] = Color.rgb(gray, gray, gray);
        }

        enlarged.setPixels(pixels, 0, nw, 0, 0, nw, nh);

        return enlarged;
    }

    private String recognizeImage(Uri uri) {
        TessBaseAPI tess = null;
        Bitmap original = null;
        Bitmap improved = null;
        try {
            File base = new File(getFilesDir(),"tesseract");
            File tessdata = new File(base,"tessdata");
            if (!tessdata.exists() && !tessdata.mkdirs()) return null;

            File trained = new File(tessdata,"rus.traineddata");
            if (!trained.exists()) {
                try (InputStream in = getAssets().open("tessdata/rus.traineddata");
                     FileOutputStream out = new FileOutputStream(trained)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n=in.read(buf))!=-1) out.write(buf,0,n);
                }
            }

            try (InputStream in = getContentResolver().openInputStream(uri)) {
                original = BitmapFactory.decodeStream(in);
            }
            if (original == null) return null;

            improved = improveBitmap(original);
            tess = new TessBaseAPI();
            if (!tess.init(base.getAbsolutePath(),"rus")) return null;

            tess.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO);
            tess.setImage(improved);
            String result = tess.getUTF8Text();
            return result == null ? "" : result.trim();

        } catch(Exception e) {
            return null;
        } finally {
            if (tess != null) {
                try { tess.recycle(); } catch(Exception ignored) {}
            }
            if (improved != null && !improved.isRecycled()) improved.recycle();
            if (original != null && !original.isRecycled()) original.recycle();
        }
    }

    private void showRecognizedText(String timetable,String bells) {
        String result = "КЛАСС: "+selectedClass+
            "\n\nРАСПИСАНИЕ УРОКОВ\n\n"+
            (timetable.isEmpty() ? "Текст не найден" : timetable)+
            "\n\n\nРАСПИСАНИЕ ЗВОНКОВ\n\n"+
            (bells.isEmpty() ? "Текст не найден" : bells);

        ScrollView scroll = new ScrollView(this);
        TextView content = text(result,14,Color.WHITE,false);
        content.setPadding(dp(16),dp(12),dp(16),dp(12));
        scroll.addView(content);

        new AlertDialog.Builder(this)
            .setTitle("Проверь распознанный текст")
            .setView(scroll)
            .setPositiveButton("Понятно",null)
            .show();
    }

    private void renderLessons() {
        if (list == null) return;
        list.removeAllViews();
        List<ScheduleStore.Lesson> all = ScheduleStore.all(this);
        List<ScheduleStore.Lesson> dayLessons = new ArrayList<>();
        for (ScheduleStore.Lesson l:all)
            if (l.day == selectedDay) dayLessons.add(l);

        if (dayLessons.isEmpty()) {
            TextView empty = text("Пока пусто. Добавь сюда свои уроки 🙂",14,muted,false);
            empty.setPadding(dp(6),dp(18),dp(6),dp(18));
            list.addView(empty);
            return;
        }

        for (ScheduleStore.Lesson lesson:dayLessons) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(15),dp(13),dp(15),dp(13));
            row.setBackground(shape(card,17));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1,-2);
            rp.bottomMargin = dp(9);
            list.addView(row,rp);

            LinearLayout times = vertical();
            row.addView(times,new LinearLayout.LayoutParams(dp(88),-2));
            times.addView(text(lesson.start,16,Color.WHITE,true));
            times.addView(text(lesson.end,12,muted,false));

            View line = new View(this);
            line.setBackgroundColor(purple);
            row.addView(line,new LinearLayout.LayoutParams(dp(3),dp(42)));

            LinearLayout info = vertical();
            info.setPadding(dp(12),0,0,0);
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            info.addView(text(lesson.subject,16,Color.WHITE,true));

            row.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setTitle("Удалить урок?")
                    .setMessage(lesson.subject+" · "+lesson.start)
                    .setNegativeButton("Отмена",null)
                    .setPositiveButton("Удалить",(d,w) -> {
                        List<ScheduleStore.Lesson> x = ScheduleStore.all(this);
                        x.remove(lesson);
                        ScheduleStore.save(this,x);
                        renderLessons();
                        updateTodaySummary();
                    }).show();
                return true;
            });
        }
    }

    private void addLesson() {
        LinearLayout box = vertical();
        box.setPadding(dp(8),dp(8),dp(8),0);
        EditText subject = field("Предмет");
        box.addView(subject);

        LinearLayout times = new LinearLayout(this);
        times.setOrientation(LinearLayout.HORIZONTAL);
        box.addView(times);

        Button start = smallButton("Начало: 08:30");
        Button end = smallButton("Конец: 09:15");
        times.addView(start,new LinearLayout.LayoutParams(0,dp(48),1));
        times.addView(end,new LinearLayout.LayoutParams(0,dp(48),1));

        final String[] a = {"08:30"};
        final String[] b = {"09:15"};
        start.setOnClickListener(v -> pickTime(a,start,"Начало"));
        end.setOnClickListener(v -> pickTime(b,end,"Конец"));

        new AlertDialog.Builder(this)
            .setTitle("Новый урок · "+ScheduleStore.dayName(selectedDay))
            .setView(box)
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Сохранить",(d,w) -> {
                String s = subject.getText().toString().trim();
                if (s.isEmpty()) {
                    Toast.makeText(this,"Введи предмет",Toast.LENGTH_SHORT).show();
                    return;
                }
                if (ScheduleStore.minutes(b[0]) <= ScheduleStore.minutes(a[0])) {
                    Toast.makeText(this,"Проверь время урока",Toast.LENGTH_SHORT).show();
                    return;
                }
                List<ScheduleStore.Lesson> x = ScheduleStore.all(this);
                x.add(new ScheduleStore.Lesson(s,"",a[0],b[0],selectedDay));
                ScheduleStore.save(this,x);
                renderLessons();
                updateTodaySummary();
                Toast.makeText(this,"Урок добавлен",Toast.LENGTH_SHORT).show();
            }).show();
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(muted);
        e.setHint(hint);
        e.setPadding(dp(12),0,dp(12),0);
        e.setBackground(shape(card,12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,dp(50));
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

    private void pickTime(String[] value,Button button,String label) {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this,(v,h,m) -> {
            value[0] = String.format(Locale.US,"%02d:%02d",h,m);
            button.setText(label+": "+value[0]);
        },c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),true).show();
    }

    private void updateTodaySummary() {
        if (todaySummary == null) return;
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        int count = 0;
        for (ScheduleStore.Lesson l:ScheduleStore.all(this))
            if (l.day == day) count++;
        todaySummary.setText(count == 0 ? "Сегодня без уроков" : count+" урок(ов) сегодня");
    }
}

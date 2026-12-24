package com.myschedule.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final String[] days={"Воскресенье","Понедельник","Вторник","Среда","Четверг","Пятница","Суббота"};
    private int selectedDay;
    private LinearLayout list;
    private TextView todaySummary;
    private int bg=Color.rgb(9,9,13), card=Color.rgb(24,24,31), muted=Color.rgb(161,161,170), purple=Color.rgb(196,181,253);

    @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg); selectedDay=Calendar.getInstance().get(Calendar.DAY_OF_WEEK); build(); }
    private GradientDrawable shape(int color,int radius) { GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d; }
    private TextView text(String s,int size,int color,boolean bold) { TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t; }
    private LinearLayout vertical() { LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l; }
    private void build() {
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);
        LinearLayout root=vertical();root.setPadding(dp(20),dp(26),dp(20),dp(24));scroll.addView(root);setContentView(scroll);
        TextView brand=text("MYSCHEDULE  ✦",12,purple,true);root.addView(brand);
        TextView title=text("Моё расписание",30,Color.WHITE,true);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(8);root.addView(title,tp);
        TextView hint=text("Уроки, кабинеты и время — всё в одном месте.",14,muted,false);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(5);root.addView(hint,tp);
        LinearLayout hero=vertical();hero.setPadding(dp(18),dp(17),dp(18),dp(17));hero.setBackground(shape(card,dp(22)));tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(24);root.addView(hero,tp);
        hero.addView(text("СЕГОДНЯ",10,muted,true));todaySummary=text("",23,Color.WHITE,true);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(8);hero.addView(todaySummary,tp);updateTodaySummary();
        TextView section=text("Расписание по дням",20,Color.WHITE,true);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(26);root.addView(section,tp);
        Spinner spinner=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,days);spinner.setAdapter(adapter);spinner.setSelection(selectedDay-1);spinner.setBackground(shape(card,dp(14)));tp=new LinearLayout.LayoutParams(-1,dp(50));tp.topMargin=dp(12);root.addView(spinner,tp);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){selectedDay=pos+1;renderLessons();}public void onNothingSelected(android.widget.AdapterView<?> p){}});
        list=vertical();tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(12);root.addView(list,tp);
        Button add=new Button(this);add.setText("＋  Добавить урок");add.setTextColor(Color.BLACK);add.setTextSize(15);add.setAllCaps(false);add.setTypeface(Typeface.DEFAULT,Typeface.BOLD);add.setBackground(shape(purple,dp(16)));tp=new LinearLayout.LayoutParams(-1,dp(54));tp.topMargin=dp(18);root.addView(add,tp);add.setOnClickListener(v->addLesson());
        TextView foot=text("Подсказка: нажми и удерживай урок, чтобы удалить его. После добавления виджет обновится автоматически.",12,muted,false);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(18);root.addView(foot,tp);
        renderLessons();
    }
    private void renderLessons() {
        if(list==null)return;list.removeAllViews();List<ScheduleStore.Lesson> all=ScheduleStore.all(this);List<ScheduleStore.Lesson> dayLessons=new ArrayList<>();for(ScheduleStore.Lesson l:all)if(l.day==selectedDay)dayLessons.add(l);
        if(dayLessons.isEmpty()){TextView empty=text("Пока пусто. Добавь сюда свои уроки 🙂",14,muted,false);empty.setPadding(dp(6),dp(18),dp(6),dp(18));list.addView(empty);return;}
        for(ScheduleStore.Lesson lesson:dayLessons){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(15),dp(13),dp(15),dp(13));row.setBackground(shape(card,dp(17)));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(9);list.addView(row,rp);
            LinearLayout times=vertical();row.addView(times,new LinearLayout.LayoutParams(dp(88),-2));times.addView(text(lesson.start,16,Color.WHITE,true));times.addView(text(lesson.end,12,muted,false));
            View line=new View(this);line.setBackgroundColor(purple);row.addView(line,new LinearLayout.LayoutParams(dp(3),dp(42)));
            LinearLayout info=vertical();info.setPadding(dp(12),0,0,0);row.addView(info,new LinearLayout.LayoutParams(0,-2,1));info.addView(text(lesson.subject,16,Color.WHITE,true));info.addView(text("Кабинет: "+(lesson.room.isEmpty()?"—":lesson.room),12,muted,false));
            row.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("Удалить урок?").setMessage(lesson.subject+" · "+lesson.start).setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,w)->{List<ScheduleStore.Lesson>x=ScheduleStore.all(this);x.remove(lesson);ScheduleStore.save(this,x);renderLessons();updateTodaySummary();}).show();return true;});
        }
    }
    private void addLesson() {
        LinearLayout box=vertical();box.setPadding(dp(8),dp(8),dp(8),0);
        EditText subject=field("Предмет (например, Математика)");EditText room=field("Кабинет (например, 214)");box.addView(subject);box.addView(room);
        LinearLayout times=new LinearLayout(this);times.setOrientation(LinearLayout.HORIZONTAL);box.addView(times);
        Button start=smallButton("Начало: 08:30"),end=smallButton("Конец: 09:15");times.addView(start,new LinearLayout.LayoutParams(0,dp(48),1));times.addView(end,new LinearLayout.LayoutParams(0,dp(48),1));
        final String[] a={"08:30"},b={"09:15"};start.setOnClickListener(v->pickTime(a,start,"Начало"));end.setOnClickListener(v->pickTime(b,end,"Конец"));
        new AlertDialog.Builder(this).setTitle("Новый урок · "+ScheduleStore.dayName(selectedDay)).setView(box).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->{
            String s=subject.getText().toString().trim(),r=room.getText().toString().trim();if(s.isEmpty()){Toast.makeText(this,"Введи название предмета",Toast.LENGTH_SHORT).show();return;}if(ScheduleStore.minutes(b[0])<=ScheduleStore.minutes(a[0])){Toast.makeText(this,"Время окончания должно быть позже начала",Toast.LENGTH_SHORT).show();return;}
            List<ScheduleStore.Lesson>x=ScheduleStore.all(this);x.add(new ScheduleStore.Lesson(s,r,a[0],b[0],selectedDay));ScheduleStore.save(this,x);renderLessons();updateTodaySummary();Toast.makeText(this,"Урок добавлен",Toast.LENGTH_SHORT).show();
        }).show();
    }
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(Color.WHITE);e.setHintTextColor(muted);e.setHint(hint);e.setPadding(dp(12),0,dp(12),0);e.setBackground(shape(card,dp(12)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(50));p.bottomMargin=dp(10);e.setLayoutParams(p);return e;}
    private Button smallButton(String s){Button b=new Button(this);b.setText(s);b.setTextSize(11);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(shape(card,dp(12)));return b;}
    private void pickTime(String[] value,Button button,String label){Calendar c=Calendar.getInstance();new TimePickerDialog(this,(v,h,m)->{value[0]=String.format(Locale.US,"%02d:%02d",h,m);button.setText(label+": "+value[0]);},c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),true).show();}
    private void updateTodaySummary(){if(todaySummary==null)return;int day=Calendar.getInstance().get(Calendar.DAY_OF_WEEK);int count=0;for(ScheduleStore.Lesson l:ScheduleStore.all(this))if(l.day==day)count++;todaySummary.setText(count==0?"Сегодня без уроков":count+" урок(ов) сегодня");}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
}

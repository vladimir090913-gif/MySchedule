package com.myschedule.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScheduleWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id: ids) updateOne(context,manager,id);
        scheduleNextBoundary(context);
    }
    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context,intent);
        String a=intent.getAction();
        if ("com.myschedule.app.REFRESH".equals(a) || Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) refreshAll(context);
    }
    public static void refreshAll(Context c) {
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        int[] ids=m.getAppWidgetIds(new ComponentName(c,ScheduleWidgetProvider.class));
        for(int id:ids) updateOne(c,m,id);
        if(ids.length>0) scheduleNextBoundary(c);
    }
    private static void updateOne(Context c, AppWidgetManager m, int id) {
        Calendar now=Calendar.getInstance(); int day=now.get(Calendar.DAY_OF_WEEK), minute=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE);
        List<ScheduleStore.Lesson> lessons=ScheduleStore.all(c);
        ScheduleStore.Lesson current=null,next=null;
        for(ScheduleStore.Lesson l:lessons) if(l.day==day) {
            if(minute>=l.startMinutes() && minute<l.endMinutes()) current=l;
            if(l.startMinutes()>minute && (next==null || l.startMinutes()<next.startMinutes())) next=l;
        }
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_schedule);
        String date=new SimpleDateFormat("EEEE, d MMMM",new Locale("ru")).format(new Date());
        v.setTextViewText(R.id.widget_day,date.toUpperCase(new Locale("ru")));
        if(current!=null) {
            v.setTextViewText(R.id.widget_title,current.subject);
            v.setTextViewText(R.id.widget_subtitle,current.start+"–"+current.end+"  ·  Кабинет "+(current.room.isEmpty()?"—":current.room));
            v.setTextViewText(R.id.widget_next_label,"СЛЕДУЮЩИЙ УРОК");
            v.setTextViewText(R.id.widget_next,next==null?"На сегодня больше уроков нет":next.subject+" · "+next.start+" · каб. "+(next.room.isEmpty()?"—":next.room));
        } else if(next!=null) {
            v.setTextViewText(R.id.widget_title,next.subject);
            v.setTextViewText(R.id.widget_subtitle,"Следующий урок · "+next.start+" · каб. "+(next.room.isEmpty()?"—":next.room));
            v.setTextViewText(R.id.widget_next_label,"ДО НАЧАЛА");
            v.setTextViewText(R.id.widget_next,"Сегодня в "+next.start);
        } else {
            v.setTextViewText(R.id.widget_title,lessons.isEmpty()?"Добавь расписание":"Уроков больше нет");
            v.setTextViewText(R.id.widget_subtitle,lessons.isEmpty()?"Нажми, чтобы настроить уроки":"Сегодня можно отдыхать ✨");
            v.setTextViewText(R.id.widget_next_label,"РАСПИСАНИЕ");
            v.setTextViewText(R.id.widget_next,"Открой MySchedule, чтобы посмотреть неделю");
        }
        Intent open=new Intent(c,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.widget_title,pi); v.setOnClickPendingIntent(R.id.widget_next,pi); v.setOnClickPendingIntent(R.id.widget_day,pi);
        m.updateAppWidget(id,v);
    }
    private static void scheduleNextBoundary(Context c) {
        Calendar now=Calendar.getInstance(); int today=now.get(Calendar.DAY_OF_WEEK), mins=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE);
        long nextAt=Long.MAX_VALUE;
        for(ScheduleStore.Lesson l:ScheduleStore.all(c)) {
            int days=(l.day-today+7)%7;
            for(int t:new int[]{l.startMinutes(),l.endMinutes()}) {
                Calendar target=(Calendar)now.clone(); target.add(Calendar.DAY_OF_YEAR,days); target.set(Calendar.HOUR_OF_DAY,t/60); target.set(Calendar.MINUTE,t%60); target.set(Calendar.SECOND,5); target.set(Calendar.MILLISECOND,0);
                if(target.getTimeInMillis()<=System.currentTimeMillis()) target.add(Calendar.DAY_OF_YEAR,7);
                nextAt=Math.min(nextAt,target.getTimeInMillis());
            }
        }
        if(nextAt==Long.MAX_VALUE)return;
        Intent i=new Intent(c,ScheduleWidgetProvider.class).setAction("com.myschedule.app.REFRESH");
        PendingIntent pi=PendingIntent.getBroadcast(c,77,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am!=null) { if(Build.VERSION.SDK_INT>=23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,nextAt,pi); else am.set(AlarmManager.RTC_WAKEUP,nextAt,pi); }
    }
}

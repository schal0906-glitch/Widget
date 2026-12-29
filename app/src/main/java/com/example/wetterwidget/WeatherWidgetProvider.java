package com.example.wetterwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class WeatherWidgetProvider extends AppWidgetProvider {

    public static final String PREFS = "widget-prefs";
    public static final String KEY_NAME = "location_name";
    public static final String KEY_LAT = "location_lat";
    public static final String KEY_LON = "location_lon";
    public static final String KEY_HAS_DATA = "weather_has_data";
    public static final String KEY_TEMP = "weather_temp";
    public static final String KEY_CONDITION = "weather_condition";
    public static final String KEY_META = "weather_meta";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }

    private void updateWidget(Context context, AppWidgetManager manager, int id) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);

        views.setTextViewText(R.id.widget_location, prefs.getString(KEY_NAME, "Wetter"));

        if (prefs.getBoolean(KEY_HAS_DATA, false)) {
            views.setTextViewText(R.id.widget_temp, prefs.getString(KEY_TEMP, "–°"));
            views.setTextViewText(R.id.widget_condition, prefs.getString(KEY_CONDITION, ""));
            views.setTextViewText(R.id.widget_meta, prefs.getString(KEY_META, ""));
        } else {
            views.setTextViewText(R.id.widget_temp, "–°");
            views.setTextViewText(R.id.widget_condition, "Tippen zum Einrichten");
            views.setTextViewText(R.id.widget_meta, "");
        }

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pi);

        manager.updateAppWidget(id, views);
    }
}

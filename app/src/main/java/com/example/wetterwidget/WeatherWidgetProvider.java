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

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }

    private void updateWidget(Context context, AppWidgetManager manager, int id) {
        final PendingResult pendingResult = goAsync();
        final Context appContext = context.getApplicationContext();
        final AppWidgetManager widgetManager = manager;
        final int widgetId = id;

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    SharedPreferences prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    String name = prefs.getString(KEY_NAME, "Berlin");
                    double lat = prefs.getFloat(KEY_LAT, 52.52f);
                    double lon = prefs.getFloat(KEY_LON, 13.405f);

                    Weather.Data data = Weather.fetchCurrent(lat, lon, name);
                    RemoteViews views = new RemoteViews(appContext.getPackageName(), R.layout.widget_layout);
                    views.setTextViewText(R.id.widget_location, data.location);
                    views.setTextViewText(R.id.widget_temp, Math.round(data.temperature) + "°");
                    views.setTextViewText(R.id.widget_condition,
                            Weather.iconForCode(data.weatherCode) + " " + Weather.textForCode(data.weatherCode));
                    views.setTextViewText(R.id.widget_meta,
                            "Gefühlt " + Math.round(data.feelsLike) + "° · " + Math.round(data.windSpeed) + " km/h");
                    attachClick(appContext, views);
                    widgetManager.updateAppWidget(widgetId, views);
                } catch (Exception e) {
                    RemoteViews views = new RemoteViews(appContext.getPackageName(), R.layout.widget_layout);
                    views.setTextViewText(R.id.widget_location, "Wetter");
                    views.setTextViewText(R.id.widget_temp, "–°");
                    views.setTextViewText(R.id.widget_condition, "Nicht erreichbar");
                    views.setTextViewText(R.id.widget_meta, "Tippen zum Öffnen");
                    attachClick(appContext, views);
                    widgetManager.updateAppWidget(widgetId, views);
                } finally {
                    pendingResult.finish();
                }
            }
        }).start();
    }

    private void attachClick(Context context, RemoteViews views) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pi);
    }
}

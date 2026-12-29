package com.example.wetterwidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        final EditText cityInput = findViewById(R.id.city_input);
        final TextView status = findViewById(R.id.status_text);
        final Button saveButton = findViewById(R.id.save_button);

        SharedPreferences prefs = getSharedPreferences(WeatherWidgetProvider.PREFS, MODE_PRIVATE);
        cityInput.setText(prefs.getString(WeatherWidgetProvider.KEY_NAME, "Berlin"));

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String city = cityInput.getText().toString().trim();
                if (city.isEmpty()) {
                    status.setText("Bitte Stadt eingeben");
                    return;
                }
                status.setText("Suche …");
                saveButton.setEnabled(false);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            double[] coords = Weather.geocode(city);
                            SharedPreferences.Editor editor =
                                    getSharedPreferences(WeatherWidgetProvider.PREFS, MODE_PRIVATE).edit();
                            editor.putString(WeatherWidgetProvider.KEY_NAME, city);
                            editor.putFloat(WeatherWidgetProvider.KEY_LAT, (float) coords[0]);
                            editor.putFloat(WeatherWidgetProvider.KEY_LON, (float) coords[1]);
                            editor.apply();
                            updateWidgets();
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    status.setText("Gespeichert: " + city);
                                    saveButton.setEnabled(true);
                                }
                            });
                        } catch (Exception e) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    status.setText("Ort nicht gefunden");
                                    saveButton.setEnabled(true);
                                }
                            });
                        }
                    }
                }).start();
            }
        });
    }

    private void updateWidgets() {
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        int[] ids = manager.getAppWidgetIds(new ComponentName(this, WeatherWidgetProvider.class));
        Intent intent = new Intent(this, WeatherWidgetProvider.class);
        intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        sendBroadcast(intent);
    }
}

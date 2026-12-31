package io.github.neomatrixcode.segclock;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.net.Uri;
import android.widget.Toast;
import android.view.View;
import android.view.WindowManager;

import java.util.Calendar;

/** Reloj de segmentos a pantalla completa. Un toque abre los ajustes. */
public class MainActivity extends Activity {

    private static final String[] COLOR_NAMES = {"Blanco", "Rojo", "Verde", "Ámbar", "Azul", "Cian"};
    private static final int[] COLORS = {
            Color.WHITE, 0xFFFF2A2A, 0xFF38FF5A, 0xFFFFB000, 0xFF4A8CFF, 0xFF30E8FF};
    private static final int NIGHT_START = 22; // hora en que baja el brillo
    private static final int NIGHT_END = 7;    // hora en que vuelve el brillo normal

    private ClockView clock;
    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running;

    private boolean use24h, showSeconds, showDate, autoNight, lockLandscape, autoStart, autoClose;
    private int colorIndex;

    /** Cierra el reloj cuando se desconecta el cargador, si el ajuste esta activo. */
    private final BroadcastReceiver unplugReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            if (autoClose) finish();
        }
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            applyNight();
            clock.invalidate();
            handler.postDelayed(this, 1000 - (System.currentTimeMillis() % 1000) + 5);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PowerService.PREFS, MODE_PRIVATE);
        // Permite activar la opcion por comando: am start ... --ez autostart true
        if (getIntent() != null && getIntent().hasExtra(PowerService.KEY_AUTOSTART)) {
            prefs.edit().putBoolean(PowerService.KEY_AUTOSTART,
                    getIntent().getBooleanExtra(PowerService.KEY_AUTOSTART, false)).apply();
        }
        autoStart = prefs.getBoolean(PowerService.KEY_AUTOSTART, false);
        autoClose = prefs.getBoolean("autoclose", true);
        use24h = prefs.getBoolean("use24h", true);
        showSeconds = prefs.getBoolean("seconds", false);
        showDate = prefs.getBoolean("date", true);
        autoNight = prefs.getBoolean("night", true);
        lockLandscape = prefs.getBoolean("landscape", true);
        colorIndex = Math.min(prefs.getInt("color", 0), COLORS.length - 1);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // El reloj se muestra encima de la pantalla de bloqueo, sin desbloquear el dispositivo.
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }

        clock = new ClockView(this);
        clock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettings();
            }
        });
        setContentView(clock);
        applySettings();
        PowerService.sync(this);

        IntentFilter unplug = new IntentFilter(Intent.ACTION_POWER_DISCONNECTED);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(unplugReceiver, unplug, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(unplugReceiver, unplug);
        }
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(unplugReceiver);
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        running = true;
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        running = false;
        handler.removeCallbacks(tick);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(android.view.WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(
                        android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    private void applySettings() {
        clock.use24h = use24h;
        clock.showSeconds = showSeconds;
        clock.showDate = showDate;
        clock.color = COLORS[colorIndex];
        setRequestedOrientation(lockLandscape
                ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
        applyNight();
        clock.invalidate();
    }

    /** De noche baja el brillo de la pantalla y atenua los segmentos. */
    private void applyNight() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean night = autoNight && (hour >= NIGHT_START || hour < NIGHT_END);
        float target = night ? 0.02f : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        if (lp.screenBrightness != target) {
            lp.screenBrightness = target;
            getWindow().setAttributes(lp);
        }
        clock.nightDim = night;
    }

    private void save() {
        prefs.edit()
                .putBoolean("use24h", use24h)
                .putBoolean("seconds", showSeconds)
                .putBoolean("date", showDate)
                .putBoolean("night", autoNight)
                .putBoolean("landscape", lockLandscape)
                .putBoolean(PowerService.KEY_AUTOSTART, autoStart)
                .putBoolean("autoclose", autoClose)
                .putInt("color", colorIndex)
                .apply();
    }

    /** Desde Android 10 solo se puede abrir una pantalla en segundo plano con este permiso. */
    private boolean needsOverlayPermission() {
        return Build.VERSION.SDK_INT >= 29 && !Settings.canDrawOverlays(this);
    }

    private void askOverlayPermission() {
        Toast.makeText(this, "Activa el permiso para que el reloj pueda abrirse solo",
                Toast.LENGTH_LONG).show();
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())));
    }

    private void showSettings() {
        String[] items = {
                "Formato: " + (use24h ? "24 horas" : "12 horas"),
                "Segundos: " + (showSeconds ? "sí" : "no"),
                "Color: " + COLOR_NAMES[colorIndex],
                "Fecha y día: " + (showDate ? "sí" : "no"),
                "Brillo nocturno (22 a 7 h): " + (autoNight ? "automático" : "apagado"),
                "Orientación: " + (lockLandscape ? "horizontal" : "según el giro"),
                "Abrir al conectar el cargador: " + (autoStart ? "sí" : "no"),
                "Cerrar al desconectar el cargador: " + (autoClose ? "sí" : "no"),
        };
        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Ajustes del reloj")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        switch (which) {
                            case 0: use24h = !use24h; break;
                            case 1: showSeconds = !showSeconds; break;
                            case 2: colorIndex = (colorIndex + 1) % COLORS.length; break;
                            case 3: showDate = !showDate; break;
                            case 4: autoNight = !autoNight; break;
                            case 5: lockLandscape = !lockLandscape; break;
                            case 6: autoStart = !autoStart; break;
                            case 7: autoClose = !autoClose; break;
                        }
                        save();
                        applySettings();
                        if (which == 6) {
                            // commit inmediato: el servicio lee el ajuste al arrancar
                            prefs.edit().putBoolean(PowerService.KEY_AUTOSTART, autoStart).commit();
                            PowerService.sync(MainActivity.this);
                            if (autoStart && needsOverlayPermission()) {
                                askOverlayPermission();
                                return;
                            }
                        }
                        showSettings(); // se reabre para seguir ajustando
                    }
                })
                .setPositiveButton("Cerrar", null)
                .create();
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                hideSystemBars();
            }
        });
        dialog.show();
    }
}

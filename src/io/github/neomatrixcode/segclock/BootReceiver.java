package io.github.neomatrixcode.segclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Vuelve a arrancar la espera del cargador despues de reiniciar el dispositivo. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
            PowerService.sync(c);
        }
    }
}

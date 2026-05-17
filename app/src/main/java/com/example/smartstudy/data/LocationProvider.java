package com.example.smartstudy.data;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

import androidx.core.content.ContextCompat;

/**
 * Minimal location helper using built-in LocationManager (no Play Services dependency).
 * Returns the last known location across providers, or null if unavailable / not permitted.
 */
public final class LocationProvider {

    private LocationProvider() {}

    public static boolean hasPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Returns the freshest last-known fix from any enabled provider, or null. */
    public static Location getLastKnownLocation(Context context) {
        if (!hasPermission(context)) return null;
        LocationManager lm = (LocationManager) context.getApplicationContext()
                .getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return null;

        Location best = null;
        try {
            for (String provider : lm.getAllProviders()) {
                Location loc = lm.getLastKnownLocation(provider);
                if (loc == null) continue;
                if (best == null || loc.getTime() > best.getTime()) best = loc;
            }
        } catch (SecurityException ignored) {
            return null;
        }
        return best;
    }
}

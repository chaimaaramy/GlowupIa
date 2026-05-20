package com.chaimaa.glowupai_rami;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocationHelper {

    public interface LocationCallback {
        void onLocationReceived(String address);
        void onError(String error);
    }

    public static void getLastLocation(Context context, LocationCallback callback) {
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            callback.onError("Permission non accordée");
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                decodeLocationAsync(context, location, callback);
            } else {
                callback.onError("Localisation indisponible. Activez le GPS.");
            }
        });
    }

    private static void decodeLocationAsync(Context context, Location location, LocationCallback callback) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                Geocoder geocoder = new Geocoder(context, Locale.getDefault());
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1, addresses -> {
                        String result;
                        if (!addresses.isEmpty()) {
                            result = formatAddress(addresses.get(0));
                        } else {
                            result = location.getLatitude() + ", " + location.getLongitude();
                        }
                        handler.post(() -> callback.onLocationReceived(result));
                    });
                } else {
                    List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                    String result;
                    if (addresses != null && !addresses.isEmpty()) {
                        result = formatAddress(addresses.get(0));
                    } else {
                        result = location.getLatitude() + ", " + location.getLongitude();
                    }
                    handler.post(() -> callback.onLocationReceived(result));
                }
            } catch (Exception e) {
                String fallback = location.getLatitude() + ", " + location.getLongitude();
                handler.post(() -> callback.onLocationReceived(fallback));
            }
        });
    }

    private static String formatAddress(Address address) {
        String city = address.getLocality();
        String country = address.getCountryName();
        if (city != null) return city + ", " + country;
        return country;
    }
}

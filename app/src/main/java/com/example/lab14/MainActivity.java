package com.example.lab14;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private static final int PERMISSION_REQUEST = 140;
    private static final String INSERT_URL = "http://10.0.2.2/map_project/createPosition.php";

    private TextView status;
    private TextView coordinates;
    private RequestQueue requestQueue;
    private LocationManager locationManager;
    private double latitude = 33.5731;
    private double longitude = -7.5898;

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            updatePosition(location.getLatitude(), location.getLongitude(), "GPS update received");
            sendPosition(latitude, longitude);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        status = findViewById(R.id.status);
        coordinates = findViewById(R.id.coordinates);
        requestQueue = Volley.newRequestQueue(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        findViewById(R.id.btnMap).setOnClickListener(v -> startActivity(new Intent(this, GoogleMapActivity.class)));
        findViewById(R.id.btnDemo).setOnClickListener(v -> {
            updatePosition(33.5731, -7.5898, "Demo OSM position ready");
            sendPosition(latitude, longitude);
        });

        updatePosition(latitude, longitude, "Waiting for location permission");
        requestPermissionsAndStart();
    }

    private void requestPermissionsAndStart() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE},
                    PERMISSION_REQUEST
            );
            return;
        }
        startLocationUpdates();
    }

    private void startLocationUpdates() {
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 60000, 150, locationListener);
            status.setText("Tracking enabled: OSM map is ready");
        } catch (SecurityException exception) {
            status.setText("Location permission is required");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates();
        } else {
            status.setText("Permission denied: demo marker remains available");
        }
    }

    private void updatePosition(double lat, double lon, String message) {
        latitude = lat;
        longitude = lon;
        status.setText(message);
        coordinates.setText("Latitude: " + latitude + "\nLongitude: " + longitude + "\nEndpoint: map_project/createPosition.php");
    }

    private void sendPosition(final double lat, final double lon) {
        status.setText("Sending position to map_project...");
        StringRequest request = new StringRequest(
                Request.Method.POST,
                INSERT_URL,
                response -> status.setText("Server response: " + response),
                error -> status.setText("Server unavailable: position kept on screen")
        ) {
            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> params = new HashMap<>();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                params.put("latitude", String.valueOf(lat));
                params.put("longitude", String.valueOf(lon));
                params.put("date", sdf.format(new Date()));
                params.put("imei", getDeviceIdentifier());
                return params;
            }
        };
        requestQueue.add(request);
    }

    private String getDeviceIdentifier() {
        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        return androidId == null ? "UNKNOWN_DEVICE" : androidId;
    }
}

package com.example.lab14;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class GoogleMapActivity extends AppCompatActivity {
    private static final String SHOW_URL = "http://10.0.2.2/map_project/getPosition.php";

    private MapView map;
    private TextView mapStatus;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().load(this, getSharedPreferences("osm", MODE_PRIVATE));
        setContentView(R.layout.activity_google_map);

        mapStatus = findViewById(R.id.mapStatus);
        map = findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);
        map.getController().setZoom(6.0);
        map.getController().setCenter(new GeoPoint(33.5731, -7.5898));

        requestQueue = Volley.newRequestQueue(this);
        loadPositions();
    }

    private void loadPositions() {
        mapStatus.setText("Loading OSM positions...");
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                SHOW_URL,
                null,
                response -> {
                    try {
                        JSONArray positions = response.getJSONArray("positions");
                        map.getOverlays().clear();
                        for (int i = 0; i < positions.length(); i++) {
                            JSONObject position = positions.getJSONObject(i);
                            addMarker(position.getDouble("latitude"), position.getDouble("longitude"), "Marker " + (i + 1));
                        }
                        mapStatus.setText("Loaded " + positions.length() + " positions from map_project");
                    } catch (Exception exception) {
                        showFallbackMarkers("JSON response could not be read");
                    }
                },
                error -> showFallbackMarkers("Server unavailable: showing demo OSM markers")
        );
        requestQueue.add(request);
    }

    private void showFallbackMarkers(String message) {
        map.getOverlays().clear();
        addMarker(33.5731, -7.5898, "Casablanca demo");
        addMarker(34.0209, -6.8416, "Rabat demo");
        mapStatus.setText(message);
    }

    private void addMarker(double lat, double lon, String title) {
        Marker marker = new Marker(map);
        marker.setPosition(new GeoPoint(lat, lon));
        marker.setTitle(title);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);
        map.getController().animateTo(new GeoPoint(lat, lon));
        map.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
    }

    @Override
    protected void onPause() {
        map.onPause();
        super.onPause();
    }
}

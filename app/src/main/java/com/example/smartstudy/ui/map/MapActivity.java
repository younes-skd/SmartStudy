package com.example.smartstudy.ui.map;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.smartstudy.BuildConfig;
import com.example.smartstudy.data.LocationProvider;
import com.example.smartstudy.databinding.ActivityMapBinding;
import com.example.smartstudy.domain.model.Quiz;
import com.example.smartstudy.ui.ViewModelFactory;
import com.google.android.material.snackbar.Snackbar;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.List;

public class MapActivity extends AppCompatActivity {
    private ActivityMapBinding binding;
    private MapViewModel viewModel;
    private MyLocationNewOverlay myLocationOverlay;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                        if (granted) enableMyLocation();
                        else Snackbar.make(binding.main,
                                "Location denied — pins still shown.", Snackbar.LENGTH_SHORT).show();
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // osmdroid must load its config before MapView is inflated.
        SharedPreferences prefs = getApplicationContext()
                .getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE);
        Configuration.getInstance().load(getApplicationContext(), prefs);
        Configuration.getInstance().setUserAgentValue(BuildConfig.APPLICATION_ID);

        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityMapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.mapView.setTileSource(TileSourceFactory.MAPNIK);
        binding.mapView.setMultiTouchControls(true);
        binding.mapView.getController().setZoom(3.0);
        // Default center — somewhere neutral (Atlantic) so the user pans to their pins.
        binding.mapView.getController().setCenter(new GeoPoint(20.0, 0.0));

        binding.fabLocate.setOnClickListener(v -> {
            if (LocationProvider.hasPermission(this)) enableMyLocation();
            else permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        });

        ViewModelFactory factory = ViewModelFactory.getInstance(this);
        viewModel = new ViewModelProvider(this, factory).get(MapViewModel.class);
        viewModel.quizHistory.observe(this, this::renderQuizPins);

        if (LocationProvider.hasPermission(this)) enableMyLocation();
    }

    private void renderQuizPins(List<Quiz> quizzes) {
        // Remove any prior pins (but keep my-location overlay if present).
        binding.mapView.getOverlays().removeIf(o -> o instanceof Marker);

        int pinCount = 0;
        GeoPoint lastWithLocation = null;
        for (Quiz q : quizzes) {
            if (!q.hasLocation()) continue;
            GeoPoint pt = new GeoPoint(q.getLatitude(), q.getLongitude());
            Marker m = new Marker(binding.mapView);
            m.setPosition(pt);
            m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            int total = q.getQuestions().size();
            String subtitle = total > 0 ? q.getScore() + " / " + total : "Score " + q.getScore();
            m.setTitle(q.getTopic());
            m.setSnippet(subtitle);
            binding.mapView.getOverlays().add(m);
            lastWithLocation = pt;
            pinCount++;
        }

        if (pinCount == 0) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.mapView.getController().setZoom(13.0);
            binding.mapView.getController().setCenter(lastWithLocation);
        }
        binding.mapView.invalidate();
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (myLocationOverlay == null) {
            myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), binding.mapView);
            myLocationOverlay.enableMyLocation();
            binding.mapView.getOverlays().add(myLocationOverlay);
        }
        // Pan to last known if no pins were able to center us.
        Location last = LocationProvider.getLastKnownLocation(this);
        if (last != null) {
            binding.mapView.getController().animateTo(new GeoPoint(last.getLatitude(), last.getLongitude()));
            binding.mapView.getController().setZoom(15.0);
        }
        binding.mapView.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        binding.mapView.onPause();
        if (myLocationOverlay != null) myLocationOverlay.disableMyLocation();
    }
}

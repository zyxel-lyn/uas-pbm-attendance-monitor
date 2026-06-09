package com.community.uaspbm.activity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.community.uaspbm.R;
import com.community.uaspbm.database.DatabaseHelper;
import com.community.uaspbm.database.SessionManager;
import com.community.uaspbm.model.AttendanceRecord;
import com.google.android.material.button.MaterialButton;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class AttendanceLocationActivity extends AppCompatActivity {
    public static final String EXTRA_ATTENDANCE_TYPE = "extra_attendance_type";
    private static final int REQUEST_LOCATION_PERMISSION = 121;
    private static final double DEFAULT_LATITUDE = DatabaseHelper.DEFAULT_LATITUDE;
    private static final double DEFAULT_LONGITUDE = DatabaseHelper.DEFAULT_LONGITUDE;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private MapView mapView;
    private Marker userMarker;
    private TextView txtAttendanceType;
    private TextView txtAddress;
    private TextView txtCoordinate;
    private EditText edtNote;
    private MaterialButton btnConfirm;
    private Double selectedLatitude;
    private Double selectedLongitude;
    private String selectedAddress = "";
    private String attendanceType = AttendanceRecord.TYPE_CHECK_IN;

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            updateSelectedLocation(location.getLatitude(), location.getLongitude(), true);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_attendance_location);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        if (!ensureLoggedIn()) {
            return;
        }

        attendanceType = getIntent().getStringExtra(EXTRA_ATTENDANCE_TYPE);
        if (!AttendanceRecord.TYPE_CHECK_OUT.equals(attendanceType)) {
            attendanceType = AttendanceRecord.TYPE_CHECK_IN;
        }

        TextView txtBack = findViewById(R.id.txtBack);
        mapView = findViewById(R.id.mapView);
        txtAttendanceType = findViewById(R.id.txtAttendanceType);
        txtAddress = findViewById(R.id.txtAddress);
        txtCoordinate = findViewById(R.id.txtCoordinate);
        edtNote = findViewById(R.id.edtNote);
        btnConfirm = findViewById(R.id.btnConfirm);

        txtAttendanceType.setText(formatType(attendanceType));
        setupMap();
        setConfirmEnabled(false);
        txtAddress.setText("Mengambil lokasi Anda...");
        txtCoordinate.setText("Menunggu koordinat...");

        txtBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> saveAttendance());

        if (hasLocationPermission()) {
            loadCurrentLocation();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
        stopLocationUpdates();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_LOCATION_PERMISSION) {
            return;
        }

        boolean granted = false;
        for (int result : grantResults) {
            if (result == PackageManager.PERMISSION_GRANTED) {
                granted = true;
                break;
            }
        }

        if (granted) {
            loadCurrentLocation();
        } else {
            Toast.makeText(this, "Izin lokasi ditolak, gunakan titik default atau tap peta.", Toast.LENGTH_LONG).show();
            updateSelectedLocation(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, true);
        }
    }

    private void setupMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(new GeoPoint(DEFAULT_LATITUDE, DEFAULT_LONGITUDE));

        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint point) {
                updateSelectedLocation(point.getLatitude(), point.getLongitude(), true);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint point) {
                updateSelectedLocation(point.getLatitude(), point.getLongitude(), true);
                return true;
            }
        };
        mapView.getOverlays().add(new MapEventsOverlay(receiver));
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void loadCurrentLocation() {
        if (!hasLocationPermission()) {
            return;
        }

        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) {
            updateSelectedLocation(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, true);
            return;
        }

        Location lastLocation = getBestLastKnownLocation(locationManager);
        if (lastLocation != null) {
            updateSelectedLocation(lastLocation.getLatitude(), lastLocation.getLongitude(), true);
            return;
        }

        requestSingleLocationUpdate(locationManager);
    }

    private Location getBestLastKnownLocation(LocationManager locationManager) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }

        Location gps = null;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            gps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        }
        Location network = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        if (gps == null) {
            return network;
        }
        if (network == null) {
            return gps;
        }
        return gps.getTime() >= network.getTime() ? gps : network;
    }

    private void requestSingleLocationUpdate(LocationManager locationManager) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        boolean requested = false;
        boolean hasFineLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (hasFineLocation && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
            requested = true;
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locationListener);
            requested = true;
        }

        if (!requested) {
            Toast.makeText(this, "Provider lokasi tidak aktif, memakai titik default.", Toast.LENGTH_LONG).show();
            updateSelectedLocation(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, true);
        }
    }

    private void stopLocationUpdates() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null || !hasLocationPermission()) {
            return;
        }
        locationManager.removeUpdates(locationListener);
    }

    private void updateSelectedLocation(double latitude, double longitude, boolean moveCamera) {
        selectedLatitude = latitude;
        selectedLongitude = longitude;
        GeoPoint point = new GeoPoint(latitude, longitude);

        if (userMarker == null) {
            userMarker = new Marker(mapView);
            userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            userMarker.setTitle("Lokasi Anda");
            mapView.getOverlays().add(userMarker);
        }
        userMarker.setPosition(point);

        if (moveCamera) {
            mapView.getController().animateTo(point);
            mapView.getController().setZoom(16.0);
        }

        selectedAddress = resolveAddress(latitude, longitude);
        txtAddress.setText(selectedAddress);
        txtCoordinate.setText(String.format(Locale.US, "%.6f, %.6f", latitude, longitude));
        setConfirmEnabled(true);
        mapView.invalidate();
    }

    private String resolveAddress(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, new Locale("id", "ID"));
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder builder = new StringBuilder();
                for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                    if (builder.length() > 0) {
                        builder.append(", ");
                    }
                    builder.append(address.getAddressLine(i));
                }
                if (builder.length() > 0) {
                    return builder.toString();
                }
            }
        } catch (IOException | IllegalArgumentException ignored) {
            // Fallback di bawah dipakai jika layanan Geocoder perangkat tidak tersedia.
        }
        return String.format(Locale.US, "Alamat tidak tersedia, koordinat: %.6f, %.6f", latitude, longitude);
    }

    private void setConfirmEnabled(boolean enabled) {
        btnConfirm.setEnabled(enabled);
        btnConfirm.setAlpha(enabled ? 1f : 0.45f);
    }

    private void saveAttendance() {
        if (selectedLatitude == null || selectedLongitude == null) {
            Toast.makeText(this, "Pilih lokasi absen terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String note = edtNote.getText().toString().trim();
        String address = TextUtils.isEmpty(selectedAddress) ? txtAddress.getText().toString() : selectedAddress;

        long result = databaseHelper.insertAttendance(
                sessionManager.getUserId(),
                attendanceType,
                selectedLatitude,
                selectedLongitude,
                address,
                TextUtils.isEmpty(note) ? "" : note);

        if (result == -1) {
            Toast.makeText(this, "Absensi hari ini sudah tidak bisa diproses untuk tipe ini", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(this, AttendanceSuccessActivity.class);
        intent.putExtra(AttendanceSuccessActivity.EXTRA_ATTENDANCE_ID, (int) result);
        startActivity(intent);
        finish();
    }

    private String formatType(String type) {
        if (AttendanceRecord.TYPE_CHECK_OUT.equals(type)) {
            return "Jenis Absensi: CHECK OUT";
        }
        return "Jenis Absensi: CHECK IN";
    }

    private boolean ensureLoggedIn() {
        if (sessionManager.isLoggedIn()) {
            return true;
        }

        Intent intent = new Intent(this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        return false;
    }
}

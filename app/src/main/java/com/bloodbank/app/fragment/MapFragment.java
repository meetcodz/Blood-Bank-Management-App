package com.bloodbank.app.fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bloodbank.app.R;
import com.bloodbank.app.model.BloodBank;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.osmdroid.api.IMapController;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;

public class MapFragment extends Fragment {

    private static final int LOCATION_PERMISSION_CODE = 101;
    private MapView mapView;
    private CardView cardBankInfo;
    private TextView tvBankName, tvBankAddress, tvBankCount;
    private FusedLocationProviderClient fusedLocationClient;
    private final List<BloodBank> bloodBanks = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_map, container, false);

        mapView = v.findViewById(R.id.map_view);
        cardBankInfo = v.findViewById(R.id.card_bank_info);
        tvBankName = v.findViewById(R.id.tv_bank_name);
        tvBankAddress = v.findViewById(R.id.tv_bank_address);
        tvBankCount = v.findViewById(R.id.tv_bank_count);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        setupMap();

        v.findViewById(R.id.fab_my_location).setOnClickListener(btn -> locateUser());
        v.findViewById(R.id.btn_close_info).setOnClickListener(btn -> cardBankInfo.setVisibility(View.GONE));

        checkLocationPermission();
        loadBloodBanks();
        return v;
    }

    private void setupMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        IMapController mapController = mapView.getController();
        mapController.setZoom((double) com.bloodbank.app.utils.Constants.DEFAULT_MAP_ZOOM);
        mapController.setCenter(new GeoPoint(com.bloodbank.app.utils.Constants.DEFAULT_LAT, com.bloodbank.app.utils.Constants.DEFAULT_LNG)); // Default center
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            locateUser();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
        }
    }

    private void locateUser() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedLocationClient.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener(location -> {
            if (location != null) centerMapOn(location.getLatitude(), location.getLongitude());
        });
    }

    private void centerMapOn(double lat, double lng) {
        GeoPoint point = new GeoPoint(lat, lng);
        mapView.getController().animateTo(point);
        mapView.getController().setZoom(14.0);

        // Add user marker
        Marker userMarker = new Marker(mapView);
        userMarker.setPosition(point);
        userMarker.setTitle("You are here");
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        mapView.getOverlays().add(userMarker);
        mapView.invalidate();
        
        fetchRealHospitals(lat, lng);
    }
    
    private void fetchRealHospitals(double lat, double lng) {
        new Thread(() -> {
            try {
                String query = "[out:json];node(around:8000," + lat + "," + lng + ")[amenity=hospital];out;";
                String urlString = "https://overpass-api.de/api/interpreter?data=" + java.net.URLEncoder.encode(query, "UTF-8");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(urlString).openConnection();
                conn.setRequestMethod("GET");
                java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) response.append(line);
                in.close();
                
                org.json.JSONObject json = new org.json.JSONObject(response.toString());
                org.json.JSONArray elements = json.getJSONArray("elements");
                
                if (!isAdded() || getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    for (int i = 0; i < elements.length(); i++) {
                        try {
                            org.json.JSONObject node = elements.getJSONObject(i);
                            double hLat = node.getDouble("lat");
                            double hLng = node.getDouble("lon");
                            String name = "Hospital";
                            if (node.has("tags") && node.getJSONObject("tags").has("name")) {
                                name = node.getJSONObject("tags").getString("name");
                            }
                            Marker marker = new Marker(mapView);
                            marker.setPosition(new GeoPoint(hLat, hLng));
                            marker.setTitle("🏥 " + name);
                            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                            mapView.getOverlays().add(marker);
                        } catch (Exception ignored) {}
                    }
                    mapView.invalidate();
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private void loadBloodBanks() {
        FirebaseDatabase.getInstance().getReference(com.bloodbank.app.utils.Constants.DB_BLOOD_BANKS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        bloodBanks.clear();
                        mapView.getOverlays().clear();

                        if (!snapshot.exists()) {
                            addSampleBloodBanks(); // Add demo data if Firebase is empty
                        } else {
                            for (DataSnapshot s : snapshot.getChildren()) {
                                BloodBank bank = s.getValue(BloodBank.class);
                                if (bank != null) bloodBanks.add(bank);
                            }
                            plotBanks();
                        }
                        tvBankCount.setText(String.valueOf(bloodBanks.size()));
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) { addSampleBloodBanks(); }
                });
    }

    private void addSampleBloodBanks() {
        bloodBanks.add(new BloodBank("1", "Gwalior Central Blood Bank", "MG Road, City Center", 26.220, 78.180, "+91-1234567890", "24/7"));
        bloodBanks.add(new BloodBank("2", "Red Cross Gwalior", "Gandhi Nagar, Sector 5", 26.210, 78.190, "+91-9876543210", "8AM-8PM"));
        bloodBanks.add(new BloodBank("3", "City Hospital Blood Bank", "Hospital Road", 26.230, 78.170, "+91-1122334455", "24/7"));
        plotBanks();
        tvBankCount.setText(String.valueOf(bloodBanks.size()));
    }

    private void plotBanks() {
        for (BloodBank bank : bloodBanks) {
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(bank.getLatitude(), bank.getLongitude()));
            marker.setTitle("🩸 " + bank.getName());
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setOnMarkerClickListener((m, map) -> {
                showBankInfo(bank);
                return true;
            });
            mapView.getOverlays().add(marker);
        }
        mapView.invalidate();
    }

    private void showBankInfo(BloodBank bank) {
        tvBankName.setText(bank.getName());
        tvBankAddress.setText(bank.getAddress() + " • " + bank.getOpenHours());
        cardBankInfo.setVisibility(View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }
}

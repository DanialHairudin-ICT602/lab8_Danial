package com.example.lab8_danial;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.Task;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;

    private FusedLocationProviderClient client;
    private LatLng currentLatLng;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 44;

    private static final String API_KEY = "AIzaSyCDxC7z_PmSXBZ4H6hZAL8oJf_hFx9DB3w";

    Button btnMosque, btnSchool, btnHospital;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        SupportMapFragment supportMapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);

        if (supportMapFragment != null) {
            supportMapFragment.getMapAsync(this);
        }

        client = LocationServices.getFusedLocationProviderClient(this);

        btnMosque = findViewById(R.id.btnMosque);
        btnSchool = findViewById(R.id.btnSchool);
        btnHospital = findViewById(R.id.btnHospital);

        btnMosque.setOnClickListener(v -> searchNearby("mosque"));
        btnSchool.setOnClickListener(v -> searchNearby("school"));
        btnHospital.setOnClickListener(v -> searchNearby("hospital"));

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        LatLng sydney = new LatLng(-34, 151);
        LatLng tamWorth = new LatLng(-31.083332, 150.916672);
        LatLng newCastle = new LatLng(-32.916668, 151.750000);
        LatLng brisbane = new LatLng(-27.470125, 153.021072);

        mMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));
        mMap.addMarker(new MarkerOptions().position(tamWorth).title("Marker in Tamworth"));
        mMap.addMarker(new MarkerOptions().position(newCastle).title("Marker in Newcastle"));
        mMap.addMarker(new MarkerOptions().position(brisbane).title("Marker in Brisbane"));

        mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 6f));

        mMap.setOnMarkerClickListener(marker -> {
            Object tag = marker.getTag();

            if (tag != null) {
                Intent intent = new Intent(MapsActivity.this, PlaceDetailActivity.class);
                intent.putExtra("place_id", tag.toString());
                startActivity(intent);
                return true;
            }

            return false;
        });

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED) {

            mMap.setMyLocationEnabled(true);
            getCurrentLocation();
        }
    }

    public void onMapSearch(View view) {
        EditText locationSearch = findViewById(R.id.editText);
        String location = locationSearch.getText().toString().trim();

        if (location.isEmpty()) {
            Toast.makeText(this, "Please enter location", Toast.LENGTH_SHORT).show();
            return;
        }

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        List<Address> addressList;

        try {
            addressList = geocoder.getFromLocationName(location, 1);

            if (addressList == null || addressList.isEmpty()) {
                Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
                return;
            }

            Address address = addressList.get(0);

            LatLng latLng = new LatLng(
                    address.getLatitude(),
                    address.getLongitude()
            );

            mMap.clear();

            mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title(location));

            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18));

        } catch (IOException e) {
            Toast.makeText(this, "Search failed. Check internet.", Toast.LENGTH_SHORT).show();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Task<Location> task = client.getLastLocation();

        task.addOnSuccessListener(location -> {
            if (location != null) {
                currentLatLng = new LatLng(
                        location.getLatitude(),
                        location.getLongitude()
                );

                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));

                mMap.addMarker(new MarkerOptions()
                        .position(currentLatLng)
                        .title("You are here")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

            } else {
                Toast.makeText(MapsActivity.this, "Unable to fetch location. Turn on GPS.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void searchNearby(String type) {
        if (currentLatLng == null) {
            Toast.makeText(this, "Location not ready yet. Turn on GPS and wait.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?"
                + "location=" + currentLatLng.latitude + "," + currentLatLng.longitude
                + "&radius=2000"
                + "&type=" + type
                + "&key=" + API_KEY;

        mMap.clear();

        mMap.addMarker(new MarkerOptions()
                .position(currentLatLng)
                .title("You are here")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");

                        if (results.length() == 0) {
                            Toast.makeText(this, "No nearby " + type + " found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        for (int i = 0; i < Math.min(results.length(), 10); i++) {
                            JSONObject place = results.getJSONObject(i);

                            JSONObject location = place
                                    .getJSONObject("geometry")
                                    .getJSONObject("location");

                            String name = place.optString("name", "Unknown Place");
                            String placeId = place.optString("place_id", "");

                            LatLng latLng = new LatLng(
                                    location.getDouble("lat"),
                                    location.getDouble("lng")
                            );

                            com.google.android.gms.maps.model.Marker marker =
                                    mMap.addMarker(new MarkerOptions()
                                            .position(latLng)
                                            .title(name)
                                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

                            if (marker != null && !placeId.isEmpty()) {
                                marker.setTag(placeId);
                            }
                        }

                        Toast.makeText(this, "Nearby " + type + " loaded", Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        Toast.makeText(this, "Error parsing results", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Request failed. Check API key / Places API.", Toast.LENGTH_LONG).show()
        );

        queue.add(request);
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            if (mMap != null) {
                if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED &&
                        ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        ) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }

                mMap.setMyLocationEnabled(true);
                getCurrentLocation();
            }

        } else {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show();
        }
    }
}
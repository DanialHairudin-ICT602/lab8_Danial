package com.example.lab8_danial;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

public class PlaceDetailActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyCDxC7z_PmSXBZ4H6hZAL8oJf_hFx9DB3w";

    ImageView imagePlace;
    TextView txtName, txtAddress, txtPhone, txtRating, txtWebsite, txtOpenNow;
    Button btnNavigate;

    double placeLat = 0;
    double placeLng = 0;

    String phone = "";
    String website = "";
    String address = "";
    String name = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        imagePlace = findViewById(R.id.imagePlace);
        txtName = findViewById(R.id.txtName);
        txtAddress = findViewById(R.id.txtAddress);
        txtPhone = findViewById(R.id.txtPhone);
        txtRating = findViewById(R.id.txtRating);
        txtWebsite = findViewById(R.id.txtWebsite);
        txtOpenNow = findViewById(R.id.txtOpenNow);
        btnNavigate = findViewById(R.id.btnNavigate);

        String placeId = getIntent().getStringExtra("place_id");

        if (placeId == null || placeId.isEmpty()) {
            Toast.makeText(this, "Place ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadPlaceDetails(placeId);

        txtPhone.setOnClickListener(v -> {
            if (!phone.isEmpty() && !phone.equals("No phone available")) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            }
        });

        txtWebsite.setOnClickListener(v -> {
            if (!website.isEmpty() && !website.equals("No website available")) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(website));
                startActivity(intent);
            }
        });

        txtAddress.setOnClickListener(v -> openGoogleMaps());

        btnNavigate.setOnClickListener(v -> openGoogleMaps());
    }

    private void loadPlaceDetails(String placeId) {
        String fields = "name,formatted_address,formatted_phone_number,rating,website,opening_hours,geometry,photo";

        String url = "https://maps.googleapis.com/maps/api/place/details/json?"
                + "place_id=" + placeId
                + "&fields=" + fields
                + "&key=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        JSONObject result = response.getJSONObject("result");

                        name = result.optString("name", "No name available");
                        address = result.optString("formatted_address", "No address available");
                        phone = result.optString("formatted_phone_number", "No phone available");
                        website = result.optString("website", "No website available");

                        double rating = result.optDouble("rating", 0.0);

                        txtName.setText(name);
                        txtAddress.setText(address);
                        txtPhone.setText(phone);
                        txtRating.setText("Rating: " + rating);
                        txtWebsite.setText(website);

                        if (result.has("opening_hours")) {
                            boolean openNow = result
                                    .getJSONObject("opening_hours")
                                    .optBoolean("open_now", false);

                            txtOpenNow.setText(openNow ? "Open now" : "Closed / status unavailable");
                        } else {
                            txtOpenNow.setText("Opening status unavailable");
                        }

                        if (result.has("geometry")) {
                            JSONObject location = result
                                    .getJSONObject("geometry")
                                    .getJSONObject("location");

                            placeLat = location.getDouble("lat");
                            placeLng = location.getDouble("lng");
                        }

                        if (result.has("photos")) {
                            String photoReference = result
                                    .getJSONArray("photos")
                                    .getJSONObject(0)
                                    .getString("photo_reference");

                            String photoUrl = "https://maps.googleapis.com/maps/api/place/photo?"
                                    + "maxwidth=600"
                                    + "&photo_reference=" + photoReference
                                    + "&key=" + API_KEY;

                            Glide.with(this)
                                    .load(photoUrl)
                                    .into(imagePlace);
                        }

                    } catch (Exception e) {
                        Toast.makeText(this, "Error loading place details", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Failed to load details. Check Places API.", Toast.LENGTH_LONG).show()
        );

        queue.add(request);
    }

    private void openGoogleMaps() {
        if (placeLat == 0 && placeLng == 0) {
            Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri gmmIntentUri = Uri.parse("google.navigation:q=" + placeLat + "," + placeLng);

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        try {
            startActivity(mapIntent);
        } catch (Exception e) {
            Uri browserUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + placeLat + "," + placeLng);
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, browserUri);
            startActivity(browserIntent);
        }
    }
}
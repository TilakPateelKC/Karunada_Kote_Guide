package com.example.karunadakoteguide;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.location.*;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends FragmentActivity implements OnMapReadyCallback {

    private static final int CAMERA_REQUEST = 101;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    private final List<POI> poiList = new ArrayList<>();
    private final List<Marker> poiMarkers = new ArrayList<>();

    private TextView fortText, menuBtn;
    private Button helpBtn;

    private boolean cameraMoved = false;
    private boolean isAudioPlaying = false;

    private FirebaseAuth auth;
    private SharedPreferences prefs;
    private SharedPreferences offlinePrefs;

    private final LatLng CHITRADURGA = new LatLng(14.2333, 76.4333);
    private final LatLng BIDAR = new LatLng(17.9136, 77.5300);
    private final LatLng GULBARGA = new LatLng(17.3297, 76.8343);
    private final LatLng MANJARABAD = new LatLng(12.9887, 75.6760);
    private final LatLng BADAMI = new LatLng(15.9149, 75.6760);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        prefs = getSharedPreferences("VisitedData", MODE_PRIVATE);
        offlinePrefs = getSharedPreferences("OfflinePack", MODE_PRIVATE);

        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        UserActivityLogger.logActivity(this, "Opened Main Map Screen", "MainActivity");

        fortText = findViewById(R.id.fortName);
        menuBtn = findViewById(R.id.menuBtn);
        helpBtn = findViewById(R.id.helpBtn);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        menuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Clicked Menu Button", "MainActivity");
            showMenuDialog();
        });

        helpBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Clicked AI Help Button", "MainActivity");
            showAIHelpDialog();
        });

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void showMenuDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        android.view.View view = getLayoutInflater().inflate(R.layout.activity_dialog_menu, null);

        Button profileMenuBtn = view.findViewById(R.id.profileMenuBtn);
        Button offlineMenuBtn = view.findViewById(R.id.offlineMenuBtn);
        Button challengeMenuBtn = view.findViewById(R.id.challengeMenuBtn);
        Button certificateMenuBtn = view.findViewById(R.id.certificateMenuBtn);
        Button summaryMenuBtn = view.findViewById(R.id.summaryMenuBtn);
        Button settingsMenuBtn = view.findViewById(R.id.settingsMenuBtn);
        Button resetMenuBtn = view.findViewById(R.id.resetMenuBtn);
        Button logoutMenuBtn = view.findViewById(R.id.logoutMenuBtn);

        AlertDialog dialog = builder.setView(view).create();

        profileMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Opened Profile", "Menu");
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        offlineMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Opened Offline Mode", "Menu");
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, OfflineActivity.class));
        });

        challengeMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Opened Photo Challenge", "Menu");
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, ChallengeActivity.class));
        });

        certificateMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Opened Explorer Certificate", "Menu");
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, CertificateActivity.class));
        });

        summaryMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Opened Visit Summary", "Menu");
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, VisitSummaryActivity.class));
        });

        settingsMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Opened Settings", "Menu");
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        resetMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "Clicked Reset Visited Progress", "Menu");
            dialog.dismiss();
            resetVisitedProgress();
        });

        logoutMenuBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "User Logged Out", "Menu");
            dialog.dismiss();

            stopBackgroundAudio();
            auth.signOut();

            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }
    private void showAIHelpDialog() {
        boolean offlineReady = offlinePrefs.getBoolean("pack_downloaded", false);

        String offlineText = offlineReady
                ? "Offline Pack: ✅ Downloaded\nLocal fort content is ready for offline use."
                : "Offline Pack: ❌ Not Downloaded\nOpen Menu → Offline Mode → Download Offline Pack.";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("AI Heritage Guide");
        builder.setMessage(
                "Welcome to Karunada Kote Guide.\n\n" +
                        offlineText + "\n\n" +
                        "How to use:\n\n" +
                        "1. Tap any fort marker to see history, route, image, and audio.\n\n" +
                        "2. Click OPEN IN GOOGLE MAPS to navigate to that fort.\n\n" +
                        "3. Click CAPTURE PHOTO to take and save fort photos.\n\n" +
                        "4. Red marker means unvisited. Green marker means visited.\n\n" +
                        "5. Audio continues in background with notification."
        );
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void resetVisitedProgress() {
        prefs.edit().clear().apply();

        for (POI poi : poiList) {
            poi.isVisited = false;
        }

        for (Marker marker : poiMarkers) {
            marker.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
        }

        updateVisitedText();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset Done");
        builder.setMessage("Visited progress has been cleared.");
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        loadPOIs();

        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        builder.include(CHITRADURGA);
        builder.include(BIDAR);
        builder.include(GULBARGA);
        builder.include(MANJARABAD);
        builder.include(BADAMI);

        mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 200));

        mMap.setOnMarkerClickListener(marker -> {
            POI poi = (POI) marker.getTag();

            if (poi != null) {
                UserActivityLogger.logActivity(this, "Clicked Fort Marker: " + poi.name, "Map");
                markVisited(poi);
                showPOIDialog(poi, false);
            }

            return false;
        });

        enableUserLocation();
        startLocationUpdates();
        updateVisitedText();
    }

    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        mMap.setMyLocationEnabled(true);
    }

    private void startLocationUpdates() {
        LocationRequest request = LocationRequest.create();
        request.setInterval(3000);
        request.setFastestInterval(2000);
        request.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationCallback callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                if (result == null) return;

                for (Location location : result.getLocations()) {

                    if (!cameraMoved) {
                        mMap.animateCamera(CameraUpdateFactory
                                .newLatLngZoom(new LatLng(
                                        location.getLatitude(),
                                        location.getLongitude()), 15));
                        cameraMoved = true;
                    }

                    checkNearbyFort(location);
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.requestLocationUpdates(request, callback, null);
    }

    private void checkNearbyFort(Location userLocation) {
        for (POI poi : poiList) {
            Location poiLocation = new Location("");
            poiLocation.setLatitude(poi.lat);
            poiLocation.setLongitude(poi.lng);

            float distance = userLocation.distanceTo(poiLocation);

            if (distance <= 200 && !poi.isVisited) {
                markVisited(poi);
                fortText.setText("📍 You are at: " + poi.name);
                showPOIDialog(poi, true);
                break;
            }
        }
    }

    private void loadPOIs() {
        poiList.clear();
        poiMarkers.clear();

        addPOI(
                "Chitradurga Gate",
                14.2335,
                76.4335,
                "ch_gate",
                "ch_audio",
                "Chitradurga Fort is one of Karnataka’s most famous hill forts. It is known for stone walls, gateways, temples, water tanks, and the brave story of Onake Obavva.",
                "Best Route: Main Gate → Onake Obavva Kindi → Temples → Water Tanks → Higher Viewpoints → Fort Walls."
        );

        addPOI(
                "Bidar Gate",
                17.9136,
                77.5300,
                "bi_gate",
                "bi_audio",
                "Bidar Fort is known for Persian-style architecture, royal palaces, strong defensive walls, gardens, and beautiful gateways.",
                "Best Route: Main Gate → Rangin Mahal → Royal Areas → Fort Walls → Water Systems → Viewpoint."
        );

        addPOI(
                "Gulbarga Gate",
                17.3297,
                76.8343,
                "gu_gate",
                "gu_audio",
                "Gulbarga Fort represents Bahmani Sultanate history. It is known for strong walls, old structures, and the famous Jama Masjid.",
                "Best Route: Entrance → Jama Masjid → Inner Walls → Old Structures → Complete Fort Walk."
        );

        addPOI(
                "Manjarabad Gate",
                12.9887,
                75.6760,
                "ma_gate",
                "ma_audio",
                "Manjarabad Fort is a star-shaped fort built by Tipu Sultan near Sakleshpur. It is famous for its unique design and hill views.",
                "Best Route: Steps → Main Entrance → Star Boundary Walk → Western Ghats Viewpoint → Return Path."
        );

        addPOI(
                "Badami Gate",
                15.9149,
                75.6760,
                "ba_gate",
                "ba_audio",
                "Badami Fort is connected with Chalukya history. It is known for rock-cut architecture, sandstone cliffs, temples, and cave surroundings.",
                "Best Route: Lower Fort → Temples → Upper Fort → Viewpoints → Badami Caves."
        );
    }

    private void addPOI(String name, double lat, double lng, String image, String audio, String history, String route) {
        POI poi = new POI();
        poi.name = name;
        poi.lat = lat;
        poi.lng = lng;
        poi.image = image;
        poi.audio = audio;
        poi.history = history;
        poi.route = route;
        poi.isVisited = prefs.getBoolean(name, false);

        poiList.add(poi);

        float markerColor = poi.isVisited
                ? BitmapDescriptorFactory.HUE_GREEN
                : BitmapDescriptorFactory.HUE_RED;

        Marker marker = mMap.addMarker(new MarkerOptions()
                .position(new LatLng(lat, lng))
                .title(name)
                .icon(BitmapDescriptorFactory.defaultMarker(markerColor)));

        if (marker != null) {
            marker.setTag(poi);
            poiMarkers.add(marker);
        }
    }

    private void markVisited(POI poi) {
        poi.isVisited = true;
        prefs.edit().putBoolean(poi.name, true).apply();

        for (Marker marker : poiMarkers) {
            POI markerPoi = (POI) marker.getTag();

            if (markerPoi != null && markerPoi.name.equals(poi.name)) {
                marker.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
                break;
            }
        }

        updateVisitedText();
    }

    private void updateVisitedText() {
        int visited = 0;

        for (POI poi : poiList) {
            if (prefs.getBoolean(poi.name, false)) {
                visited++;
            }
        }

        int total = poiList.size();

        if (total == 0) {
            fortText.setText("Visited: 0/0 (0%)");
            return;
        }

        int percent = (visited * 100) / total;

        boolean offlineReady = offlinePrefs.getBoolean("pack_downloaded", false);

        if (offlineReady) {
            fortText.setText("Offline ✅ | Visited: " + visited + "/" + total + " (" + percent + "%)");
        } else {
            fortText.setText("Visited: " + visited + "/" + total + " (" + percent + "%)");
        }
    }

    private int getImageId(String name) {
        switch (name) {
            case "ch_gate":
                return R.drawable.ch_gate;
            case "bi_gate":
                return R.drawable.bi_gate;
            case "gu_gate":
                return R.drawable.gu_gate;
            case "ma_gate":
                return R.drawable.ma_gate;
            case "ba_gate":
                return R.drawable.ba_gate;
            default:
                return 0;
        }
    }

    private void showPOIDialog(POI poi, boolean autoPlay) {
        UserActivityLogger.logActivity(this, "Opened Fort Details Dialog: " + poi.name, "POI Dialog");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_poi, null);

        android.widget.ImageView image = view.findViewById(R.id.poiImage);
        android.widget.TextView title = view.findViewById(R.id.poiTitle);
        android.widget.TextView history = view.findViewById(R.id.poiHistory);
        android.widget.TextView route = view.findViewById(R.id.poiRoute);
        android.widget.Button routeBtn = view.findViewById(R.id.routeBtn);
        android.widget.Button openMapBtn = view.findViewById(R.id.openMapBtn);
        android.widget.Button playBtn = view.findViewById(R.id.playBtn);
        android.widget.Button photoBtn = view.findViewById(R.id.photoBtn);
        android.widget.Button closeBtn = view.findViewById(R.id.closeBtn);

        title.setText(poi.name);
        history.setText(poi.history);
        route.setText(poi.route);

        int imageId = getImageId(poi.image);
        if (imageId != 0) {
            image.setImageResource(imageId);
        }

        AlertDialog dialog = builder.setView(view).create();

        routeBtn.setOnClickListener(v -> showRouteDialog(poi));
        openMapBtn.setOnClickListener(v -> openInGoogleMaps(poi));
        playBtn.setOnClickListener(v -> playPauseAudio(poi, playBtn));
        photoBtn.setOnClickListener(v -> openCamera());
        closeBtn.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        if (autoPlay) {
            playPauseAudio(poi, playBtn);
        }
    }

    private void showRouteDialog(POI poi) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Guide Route - " + poi.name);
        builder.setMessage(
                poi.route + "\n\n" +
                        "Travel Tips:\n\n" +
                        "• Start slowly from the entrance.\n" +
                        "• Listen to the audio before moving to the next spot.\n" +
                        "• Take photos at important points.\n" +
                        "• Carry water and follow safety boards.\n" +
                        "• Use the map to return safely."
        );

        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void openInGoogleMaps(POI poi) {
        String uri = "google.navigation:q=" + poi.lat + "," + poi.lng + "&mode=w";
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapIntent.setPackage("com.google.android.apps.maps");

        try {
            UserActivityLogger.logActivity(this, "Opened Google Maps Navigation: " + poi.name, "Google Maps");
            startActivity(mapIntent);
        } catch (Exception e) {
            String browserUri = "https://www.google.com/maps/search/?api=1&query=" + poi.lat + "," + poi.lng;
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(browserUri));
            startActivity(browserIntent);
            Toast.makeText(this, "Opening in browser", Toast.LENGTH_SHORT).show();
        }
    }

    private void playPauseAudio(POI poi, android.widget.Button playBtn) {
        try {
            if (!isAudioPlaying) {
                Intent intent = new Intent(MainActivity.this, AudioService.class);
                intent.putExtra("action", AudioService.ACTION_PLAY);
                intent.putExtra("audio", poi.audio);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }

                isAudioPlaying = true;
                playBtn.setText("⏸ PAUSE AUDIO");

                UserActivityLogger.logActivity(this, "Audio Started: " + poi.name, "Audio Service");

            } else {
                Intent intent = new Intent(MainActivity.this, AudioService.class);
                intent.putExtra("action", AudioService.ACTION_PAUSE);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }

                isAudioPlaying = false;
                playBtn.setText("▶ PLAY AUDIO");

                UserActivityLogger.logActivity(this, "Audio Paused: " + poi.name, "Audio Service");
            }

        } catch (Exception e) {
            Toast.makeText(this, "Audio error", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST);
            return;
        }

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        try {
            startActivityForResult(intent, CAMERA_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();

            if (extras != null) {
                Bitmap photo = (Bitmap) extras.get("data");

                if (photo != null) {
                    String savedURL = MediaStore.Images.Media.insertImage(
                            getContentResolver(),
                            photo,
                            "Karunada_Kote_Photo",
                            "Captured from Karunada Kote Guide"
                    );

                    if (savedURL != null) {
                        Toast.makeText(this, "Photo saved to gallery", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Photo captured but not saved", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private void stopBackgroundAudio() {
        try {
            Intent intent = new Intent(MainActivity.this, AudioService.class);
            intent.putExtra("action", AudioService.ACTION_STOP);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }

            isAudioPlaying = false;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
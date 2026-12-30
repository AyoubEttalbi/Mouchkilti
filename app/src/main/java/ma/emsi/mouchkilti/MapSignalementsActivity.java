/* 
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : MapSignalementsActivity.java 
 * Description  : Carte OSM interactive avec un repère par signalement
 * Responsable(s) : 
 *   - Souhail BECHCHARI
 */
package ma.emsi.mouchkilti;

import android.content.Intent;
import android.os.Bundle;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;


public class MapSignalementsActivity extends BaseActivity {

    private MapView mapView;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_map_signalements);

        db = new DatabaseHelper(this);
        mapView = findViewById(R.id.mapView);

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setBuiltInZoomControls(true);
        mapView.setMultiTouchControls(true);

        IMapController controller = mapView.getController();
        controller.setZoom(6.0);
        controller.setCenter(new GeoPoint(32.5, -7.0));

        findViewById(R.id.btnRetourListe).setOnClickListener(v -> finish());
    }

    // Recharge les repères à chaque retour sur la carte
    private void showMarkers() {
        mapView.getOverlays().clear();
        for (Signalement signalement : db.getAll()) {
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(signalement.getLatitude(), signalement.getLongitude()));
            marker.setTitle(signalement.getTitre());
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setOnMarkerClickListener((m, v) -> {
                Intent intent = new Intent(this, DetailSignalementActivity.class);
                intent.putExtra("SIGNALEMENT_ID", signalement.getId());
                startActivity(intent);
                return true;
            });
            mapView.getOverlays().add(marker);
        }
        mapView.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        showMarkers();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}

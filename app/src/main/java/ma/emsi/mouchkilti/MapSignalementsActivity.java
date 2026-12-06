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

import java.util.ArrayList;

public class MapSignalementsActivity extends BaseActivity {

    private MapView mapView;
    private ArrayList<Signalement> signalements;

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_map_signalements);

        mapView = findViewById(R.id.mapView);
        signalements = new ArrayList<>();
        if (getIntent() != null && getIntent().hasExtra("SIGNALEMENT_LIST")) {
            Object extra = getIntent().getSerializableExtra("SIGNALEMENT_LIST");
            if (extra instanceof ArrayList) {
                signalements = (ArrayList<Signalement>) extra;
            }
        }

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setBuiltInZoomControls(true);
        mapView.setMultiTouchControls(true);

        IMapController controller = mapView.getController();
        controller.setZoom(6.0);
        controller.setCenter(new GeoPoint(32.5, -7.0));

        for (Signalement signalement : signalements) {
            if (signalement.getLatitude() == 0 && signalement.getLongitude() == 0) {
                continue;
            }
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(signalement.getLatitude(), signalement.getLongitude()));
            marker.setTitle(signalement.getTitre());
            marker.setSnippet(signalement.getLocalisation() + " — " + signalement.getStatut());
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

            Signalement current = signalement;
            marker.setOnMarkerClickListener((m, v) -> {
                Intent intent = new Intent(this, DetailSignalementActivity.class);
                intent.putExtra("SIGNALEMENT_OBJ", current);
                startActivity(intent);
                return true;
            });
            mapView.getOverlays().add(marker);
        }

        findViewById(R.id.btnRetourListe).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}

/* 
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : SignalementAdapter.java 
 * Description  : Adaptateur personnalisé ArrayAdapter pour afficher la collection de signalements
 * Responsable(s) : 
 *   - Souhail BECHCHARI
 */
package ma.emsi.mouchkilti;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import java.util.List;

public class SignalementAdapter extends ArrayAdapter<Signalement> {

    public SignalementAdapter(Context context, List<Signalement> list) {
        super(context, 0, list);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_signalement, parent, false);
        }

        Signalement item = getItem(position);
        TextView tvStatut = convertView.findViewById(R.id.tvItemStatut);
        ((TextView) convertView.findViewById(R.id.tvItemTitre)).setText(item.getTitre());
        ((TextView) convertView.findViewById(R.id.tvItemCategorie)).setText("Catégorie : " + item.getCategorie());
        ((TextView) convertView.findViewById(R.id.tvItemLocalisation)).setText("Lieu : " + item.getLocalisation());
        tvStatut.setText(item.getStatut());
        styleStatut(tvStatut, item.getStatut());

        return convertView;
    }

    /** Couleurs de la pastille selon le statut (liste et détail). */
    static void styleStatut(TextView view, String statut) {
        int background = R.drawable.bg_pill_pending;
        int color = R.color.status_pending_color;
        if ("Résolu".equals(statut)) {
            background = R.drawable.bg_pill_resolved;
            color = R.color.status_resolved_color;
        } else if ("En cours".equals(statut)) {
            background = R.drawable.bg_pill_progress;
            color = R.color.status_in_progress_color;
        }
        view.setBackgroundResource(background);
        view.setTextColor(ContextCompat.getColor(view.getContext(), color));
    }
}

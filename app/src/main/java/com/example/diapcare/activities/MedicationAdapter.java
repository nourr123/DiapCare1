package com.example.diapcare.activities;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.Medication;
import com.example.diapcare.utils.SessionManager;
import java.util.List;

public class MedicationAdapter extends BaseAdapter {

    private MedicationListActivity context;
    private List<Medication> medicationList;
    private AppDatabase database;

    public MedicationAdapter(MedicationListActivity context, List<Medication> medicationList) {
        this.context = context;
        this.medicationList = medicationList;
        this.database = AppDatabase.getInstance(context);
    }

    @Override
    public int getCount() {
        return medicationList.size();
    }

    @Override
    public Object getItem(int position) {
        return medicationList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_medication, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tv_med_name);
            holder.tvDosage = convertView.findViewById(R.id.tv_med_dosage);
            holder.tvTimes = convertView.findViewById(R.id.tv_med_times);
            holder.btnEdit = convertView.findViewById(R.id.btn_edit);
            holder.btnDelete = convertView.findViewById(R.id.btn_delete);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Medication medication = medicationList.get(position);

        holder.tvName.setText(medication.getName());
        holder.tvDosage.setText(medication.getDosage());

        String times = medication.getTimes();
        if (times != null && !times.isEmpty()) {
            times = times.replace("[", "").replace("]", "").replace("\"", "");
            holder.tvTimes.setText(times);
        } else {
            holder.tvTimes.setText("Horaires non définis");
        }

        holder.btnEdit.setOnClickListener(v -> context.openEditMedication(medication));
        holder.btnDelete.setOnClickListener(v -> showDeleteConfirmation(medication, position));

        return convertView;
    }

    private void showDeleteConfirmation(Medication medication, int position) {
        // Inflate le layout personnalisé
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_confirm_delete_medication, null);

        // Mettre le nom du médicament dans le message
        TextView tvMessage = dialogView.findViewById(R.id.tv_dialog_message);
        tvMessage.setText("Voulez-vous vraiment supprimer \"" + medication.getName() + "\" ?");

        // Créer le dialog
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(context)
                .setView(dialogView)
                .create();

        // Coins arrondis
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Bouton Annuler
        dialogView.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());

        // Bouton Supprimer
        dialogView.findViewById(R.id.btn_confirm).setOnClickListener(v -> {
            deleteMedication(medication, position);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void deleteMedication(Medication medication, int position) {
        new Thread(() -> {
            database.medicationDao().delete(medication);

            context.runOnUiThread(() -> {
                medicationList.remove(position);
                notifyDataSetChanged();
                Toast.makeText(context, "Médicament supprimé", Toast.LENGTH_SHORT).show();

                if (medicationList.isEmpty()) {
                    context.showEmptyMessage();
                }
            });
        }).start();
    }

    static class ViewHolder {
        TextView tvName;
        TextView tvDosage;
        TextView tvTimes;
        ImageView btnEdit;
        ImageView btnDelete;
    }
}
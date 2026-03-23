package com.example.diapcare.activities;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.example.diapcare.R;
import com.example.diapcare.models.Medication;
import java.util.List;

public class HistoryAdapter extends BaseAdapter {

    private HistoryActivity context;
    private List<Medication> medicationList;

    public HistoryAdapter(HistoryActivity context, List<Medication> medicationList) {
        this.context = context;
        this.medicationList = medicationList;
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tv_med_name);
            holder.tvDosage = convertView.findViewById(R.id.tv_med_dosage);
            holder.tvTimes = convertView.findViewById(R.id.tv_med_times);
            holder.btnReactivate = convertView.findViewById(R.id.btn_reactivate);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Medication medication = medicationList.get(position);

        holder.tvName.setText(medication.getName());
        holder.tvDosage.setText(medication.getDosage());

        // Afficher les horaires
        String times = medication.getTimes();
        if (times != null && !times.isEmpty()) {
            times = times.replace("[", "").replace("]", "").replace("\"", "");
            holder.tvTimes.setText("🕐 " + times);
        } else {
            holder.tvTimes.setText("🕐 Horaires non définis");
        }

        holder.btnReactivate.setOnClickListener(v -> {
            context.reactivateMedication(medication, position);
        });

        return convertView;
    }

    static class ViewHolder {
        TextView tvName;
        TextView tvDosage;
        TextView tvTimes;
        ImageView btnReactivate;
    }
}
package com.example.diapcare.activities;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.diapcare.R;
import com.example.diapcare.models.Appointment;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    public interface OnAppointmentAction {
        void onEdit(Appointment appointment);
        void onDelete(Appointment appointment);
    }

    private List<Appointment> list;
    private OnAppointmentAction listener;

    public AppointmentAdapter(List<Appointment> list, OnAppointmentAction listener) {
        this.list = list;
        this.listener = listener;
    }

    public void setList(List<Appointment> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appointment a = list.get(position);

        holder.tvTitre.setText(a.getTitre());

        // Afficher médecin seulement s'il est renseigné
        if (a.getMedecin() != null && !a.getMedecin().isEmpty()) {
            holder.tvMedecin.setText("Dr. " + a.getMedecin());
            holder.tvMedecin.setVisibility(View.VISIBLE);
        } else {
            holder.tvMedecin.setVisibility(View.GONE);
        }

        holder.tvDatetime.setText(a.getDate() + " à " + a.getHeure());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(a));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(a));
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitre, tvMedecin, tvDatetime;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View v) {
            super(v);
            tvTitre = v.findViewById(R.id.tv_titre);
            tvMedecin = v.findViewById(R.id.tv_medecin);
            tvDatetime = v.findViewById(R.id.tv_datetime);
            btnEdit = v.findViewById(R.id.btn_edit);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}
package com.example.itor.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itor.R;
import com.example.itor.models.Appointment;

import java.util.List;

public class AppointmentsAdapter extends RecyclerView.Adapter<AppointmentsAdapter.AppointmentViewHolder> {

    private List<Appointment> appointments;

    public AppointmentsAdapter(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);

        holder.tvTime.setText(appointment.getStartTime());
        holder.tvDate.setText(appointment.getDate());

        // כאן הסרנו את הצגת השם כי מחקנו אותו מה-XML

        // טיפול בסוג התור (תרגום לעברית)
        if (Appointment.TYPE_FULL.equals(appointment.getType())) {
            holder.tvType.setText("תספורת + זקן");
        } else if (Appointment.TYPE_HAIRCUT.equals(appointment.getType())) {
            holder.tvType.setText("תספורת גבר");
        } else if (Appointment.TYPE_BEARD.equals(appointment.getType())) {
            holder.tvType.setText("סידור זקן");
        } else {
            holder.tvType.setText("אחר");
        }
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    public static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvDate, tvType;
        // מחקנו את tvClientName

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);
            // מחקנו את הקישור לשם הלקוח
        }
    }
}

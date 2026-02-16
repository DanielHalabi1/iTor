package com.example.itor.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.itor.R;
import com.example.itor.models.Appointment;
import java.util.List;

public class AdminAppointmentsAdapter extends RecyclerView.Adapter<AdminAppointmentsAdapter.ViewHolder> {

    private List<Appointment> appointments;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onDeleteClick(Appointment appointment);
    }

    public AdminAppointmentsAdapter(List<Appointment> appointments, OnItemClickListener listener) {
        this.appointments = appointments;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // שים לב: אנחנו טוענים את item_appointment_admin
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appointment app = appointments.get(position);

        holder.tvTime.setText(app.getStartTime());
        holder.tvDate.setText(app.getDate());
        holder.tvClientName.setText(app.getClientName());

        // בדיקה אם זו חסימה או תור רגיל
        if ("BLOCKED".equals(app.getType())) {
            holder.tvType.setText("⛔ יום/שעה חסומים");
            holder.tvType.setTextColor(android.graphics.Color.RED);
            holder.tvClientName.setText("מנהל המערכת");
        } else {
            // תרגום רגיל
            String typeHebrew = "תור";
            if (Appointment.TYPE_HAIRCUT.equals(app.getType())) typeHebrew = "תספורת גבר";
            else if (Appointment.TYPE_FULL.equals(app.getType())) typeHebrew = "תספורת + זקן";
            else if (Appointment.TYPE_BEARD.equals(app.getType())) typeHebrew = "סידור זקן";

            holder.tvType.setText(typeHebrew);
            holder.tvType.setTextColor(android.graphics.Color.BLUE); // צבע רגיל
        }

        holder.btnDelete.setText("בטל/מחק");
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(app));
    }

    @Override
    public int getItemCount() { return appointments.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvDate, tvClientName, tvType;
        Button btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvClientName = itemView.findViewById(R.id.tvClientName);
            tvType = itemView.findViewById(R.id.tvType);
            btnDelete = itemView.findViewById(R.id.btnAdminCancel);
        }
    }
}

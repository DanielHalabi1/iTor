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

public class MyAppointmentsAdapter extends RecyclerView.Adapter<MyAppointmentsAdapter.ViewHolder> {

    private List<Appointment> appointments;
    private OnCancelClickListener listener;

    public interface OnCancelClickListener {
        void onCancelClick(Appointment appointment);
    }

    public MyAppointmentsAdapter(List<Appointment> appointments, OnCancelClickListener listener) {
        this.appointments = appointments;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appointment app = appointments.get(position);

        holder.tvTime.setText(app.getStartTime());
        holder.tvDate.setText(app.getDate());

        // המרת סוג הטיפול לעברית
        String typeHebrew = "תור";
        if (Appointment.TYPE_HAIRCUT.equals(app.getType())) typeHebrew = "תספורת גבר";
        else if (Appointment.TYPE_FULL.equals(app.getType())) typeHebrew = "תספורת + זקן";
        else if (Appointment.TYPE_BEARD.equals(app.getType())) typeHebrew = "סידור זקן";

        holder.tvType.setText(typeHebrew);

        // לחיצה על כפתור הביטול
        holder.btnCancel.setOnClickListener(v -> {
            listener.onCancelClick(app);
        });
    }

    @Override
    public int getItemCount() { return appointments.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvDate, tvType;
        Button btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}

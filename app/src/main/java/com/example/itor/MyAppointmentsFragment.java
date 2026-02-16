package com.example.itor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itor.adapters.MyAppointmentsAdapter;
import com.example.itor.models.Appointment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyAppointmentsFragment extends Fragment {

    private RecyclerView rvMyAppointments;
    private Button btnNewAppointment;
    private String currentUid;
    private DatabaseReference mDatabase;

    public MyAppointmentsFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_appointments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mDatabase = FirebaseDatabase.getInstance().getReference();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        rvMyAppointments = view.findViewById(R.id.rvMyAppointments);
        btnNewAppointment = view.findViewById(R.id.btnNewAppointment);
        rvMyAppointments.setLayoutManager(new LinearLayoutManager(getContext()));

        loadMyAppointments();

        btnNewAppointment.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_myAppointmentsFragment_to_serviceSelectionFragment);
        });
    }

    private void loadMyAppointments() {
        mDatabase.child("appointments").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Appointment> myList = new ArrayList<>();

                // מגדירים פורמט כדי להבין את התאריך והשעה (למשל: 14/1/2026 09:45)
                SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                Date now = new Date(); // הזמן הנוכחי

                for (DataSnapshot dateSnapshot : snapshot.getChildren()) {
                    for (DataSnapshot timeSnapshot : dateSnapshot.getChildren()) {
                        Appointment app = timeSnapshot.getValue(Appointment.class);

                        if (app != null) {
                            // מנסים להמיר את התאריך והשעה של התור לזמן אמיתי
                            try {
                                String appointmentDateTime = app.getDate() + " " + app.getStartTime();
                                Date date = format.parse(appointmentDateTime);

                                if (date != null && date.before(now)) {
                                    // --- התור עבר! מוחקים אותו מהדאטה בייס ---
                                    String safeDate = app.getDate().replace("/", "-");
                                    mDatabase.child("appointments").child(safeDate).child(app.getStartTime()).removeValue();
                                    // לא מוסיפים אותו לרשימה (continue)
                                    continue;
                                }

                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            // אם התור לא עבר, והוא שייך למשתמש הנוכחי -> מציגים אותו
                            if (currentUid != null && currentUid.equals(app.getClientUid())) {
                                myList.add(app);
                            }
                        }
                    }
                }

                MyAppointmentsAdapter adapter = new MyAppointmentsAdapter(myList, appointment -> {
                    showCancelConfirmationDialog(appointment);
                });

                rvMyAppointments.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void showCancelConfirmationDialog(Appointment appointment) {
        new AlertDialog.Builder(getContext())
                .setTitle("ביטול תור")
                .setMessage("האם אתה בטוח שברצונך לבטל את התור בתאריך " + appointment.getDate() + " בשעה " + appointment.getStartTime() + "?")
                .setPositiveButton("כן, בטל תור", (dialog, which) -> {
                    deleteAppointmentFromFirebase(appointment);
                })
                .setNegativeButton("לא", null)
                .show();
    }

    private void deleteAppointmentFromFirebase(Appointment appointment) {
        String safeDate = appointment.getDate().replace("/", "-");

        mDatabase.child("appointments").child(safeDate).child(appointment.getStartTime())
                .removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(getContext(), "התור בוטל בהצלחה", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "שגיאה בביטול התור", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
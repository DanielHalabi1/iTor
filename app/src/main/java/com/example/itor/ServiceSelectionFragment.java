package com.example.itor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog; // לייבא את זה
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase; // לייבא את זה
import com.google.firebase.database.ValueEventListener;

public class ServiceSelectionFragment extends Fragment {

    public ServiceSelectionFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_service_selection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- בדיקת הודעות מנהל ---
        checkUserNotifications();
        // -------------------------

        Button btnHaircut = view.findViewById(R.id.btnHaircut);
        Button btnHaircutBeard = view.findViewById(R.id.btnHaircutBeard);
        Button btnBeard = view.findViewById(R.id.btnBeard);
        Button btnMyAppointments = view.findViewById(R.id.btnMyAppointments);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Navigation.findNavController(v).navigate(R.id.action_serviceSelectionFragment_to_loginFragment);
        });

        btnMyAppointments.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_serviceSelectionFragment_to_myAppointmentsFragment);
        });

        btnHaircut.setOnClickListener(v -> navigateToCalendar(v, 15, "תספורת גבר"));
        btnHaircutBeard.setOnClickListener(v -> navigateToCalendar(v, 30, "תספורת + זקן"));
        btnBeard.setOnClickListener(v -> navigateToCalendar(v, 15, "סידור זקן"));
    }

    // --- הפונקציה החדשה שבודקת הודעות ---
    private void checkUserNotifications() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference notifRef = FirebaseDatabase.getInstance().getReference().child("notifications").child(uid);

        notifRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // עוברים על כל ההודעות (אם יש כמה)
                    for (DataSnapshot msgSnapshot : snapshot.getChildren()) {
                        String msg = msgSnapshot.getValue(String.class);

                        // הצגת הודעה ללקוח
                        new AlertDialog.Builder(getContext())
                                .setTitle("עדכון חשוב")
                                .setMessage(msg)
                                .setPositiveButton("הבנתי", null)
                                .setIcon(android.R.drawable.ic_dialog_alert)
                                .show();

                        // מחיקת ההודעה כדי שלא תופיע שוב
                        msgSnapshot.getRef().removeValue();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void navigateToCalendar(View view, int duration, String serviceName) {
        Bundle args = new Bundle();
        args.putInt("duration", duration);
        args.putString("serviceName", serviceName);
        Navigation.findNavController(view).navigate(R.id.action_serviceSelectionFragment_to_appointmentsFragment, args);
    }
}
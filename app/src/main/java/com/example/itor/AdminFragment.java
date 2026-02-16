package com.example.itor;

import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.itor.adapters.AdminAppointmentsAdapter;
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
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class AdminFragment extends Fragment {

    private RecyclerView rvAdminAppointments;
    private CalendarView adminCalendar;
    private TextView tvAdminDate;
    private Button btnBlockSlot, btnBlockDay, btnAdminExit;

    private DatabaseReference mDatabase;
    private String selectedDateStr = "";

    public AdminFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mDatabase = FirebaseDatabase.getInstance().getReference();

        rvAdminAppointments = view.findViewById(R.id.rvAdminAppointments);
        adminCalendar = view.findViewById(R.id.adminCalendar);
        tvAdminDate = view.findViewById(R.id.tvAdminDate);
        btnBlockSlot = view.findViewById(R.id.btnBlockSlot);
        btnBlockDay = view.findViewById(R.id.btnBlockDay);
        btnAdminExit = view.findViewById(R.id.btnAdminExit);

        rvAdminAppointments.setLayoutManager(new LinearLayoutManager(getContext()));

        // חסימת ימים שעברו בלוח השנה
        adminCalendar.setMinDate(System.currentTimeMillis());

        // אתחול תאריך להיום
        Calendar calendar = Calendar.getInstance();
        updateSelectedDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        adminCalendar.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            updateSelectedDate(year, month, dayOfMonth);
        });

        btnBlockSlot.setOnClickListener(v -> showBlockSlotDialog());
        btnBlockDay.setOnClickListener(v -> showBlockDayConfirmation());

        // כפתור יציאה
        btnAdminExit.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Navigation.findNavController(v).navigate(R.id.action_adminFragment_to_loginFragment);
        });
    }

    private void updateSelectedDate(int year, int month, int day) {
        selectedDateStr = day + "/" + (month + 1) + "/" + year;
        tvAdminDate.setText("תאריך נבחר: " + selectedDateStr);
        loadAppointmentsForDate(selectedDateStr);
    }

    private void loadAppointmentsForDate(String dateStr) {
        String safeDate = dateStr.replace("/", "-");
        mDatabase.child("appointments").child(safeDate).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Appointment> dailyList = new ArrayList<>();
                for (DataSnapshot timeSnapshot : snapshot.getChildren()) {
                    Appointment app = timeSnapshot.getValue(Appointment.class);
                    if (app != null) {
                        dailyList.add(app);
                    }
                }
                AdminAppointmentsAdapter adapter = new AdminAppointmentsAdapter(dailyList, appointment -> {
                    // בדיקה למקרה שהמסך היה פתוח מאתמול
                    if (isPastDate(selectedDateStr)) {
                        Toast.makeText(getContext(), "לא ניתן לשנות היסטוריה", Toast.LENGTH_SHORT).show();
                    } else {
                        showDeleteDialog(appointment);
                    }
                });
                rvAdminAppointments.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // --- חסימת שעה ספציפית (עם רשימה נגללת) ---
    private void showBlockSlotDialog() {
        if (isPastDate(selectedDateStr)) {
            Toast.makeText(getContext(), "לא ניתן לחסום תאריך שעבר", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> timeSlots = new ArrayList<>();
        for (int h = 9; h < 18; h++) {
            for (int m = 0; m < 60; m += 15) {
                timeSlots.add(String.format("%02d:%02d", h, m));
            }
        }

        String[] timesArray = timeSlots.toArray(new String[0]);

        new AlertDialog.Builder(getContext())
                .setTitle("בחר שעה לחסימה")
                .setItems(timesArray, (dialog, which) -> {
                    String selectedTime = timesArray[which];
                    saveBlockedSlot(selectedTime);
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    // --- חסימת יום שלם ---
    private void showBlockDayConfirmation() {
        if (isPastDate(selectedDateStr)) {
            Toast.makeText(getContext(), "לא ניתן לחסום תאריך שעבר", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(getContext())
                .setTitle("חסימת יום שלם")
                .setMessage("פעולה זו תחסום את כל השעות הפנויות בתאריך " + selectedDateStr + ".")
                .setPositiveButton("חסום הכל", (dialog, which) -> {
                    blockEntireDay();
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    private boolean isPastDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = sdf.parse(dateStr);
            Date today = new Date();

            Calendar calDate = Calendar.getInstance(); calDate.setTime(date);
            Calendar calToday = Calendar.getInstance(); calToday.setTime(today);

            if (calDate.get(Calendar.YEAR) == calToday.get(Calendar.YEAR) &&
                    calDate.get(Calendar.DAY_OF_YEAR) == calToday.get(Calendar.DAY_OF_YEAR)) {
                return false;
            }

            return date.before(today);
        } catch (ParseException e) {
            return false;
        }
    }

    private void blockEntireDay() {
        for (int h = 9; h < 18; h++) {
            for (int m = 0; m < 60; m += 15) {
                saveBlockedSlot(String.format("%02d:%02d", h, m));
            }
        }
        Toast.makeText(getContext(), "היום נחסם בהצלחה", Toast.LENGTH_SHORT).show();
    }

    private void saveBlockedSlot(String time) {
        String safeDate = selectedDateStr.replace("/", "-");
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String id = UUID.randomUUID().toString();

        Appointment blockedApp = new Appointment(id, selectedDateStr, time, "BLOCKED", uid, "חסימה");

        DatabaseReference slotRef = mDatabase.child("appointments").child(safeDate).child(time);
        slotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    slotRef.setValue(blockedApp);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // --- מחיקה/ביטול וקריאה לפונקציה החדשה ---
    private void showDeleteDialog(Appointment appointment) {
        String msg = "BLOCKED".equals(appointment.getType()) ?
                "לבטל את החסימה ב-" + appointment.getStartTime() + "?" :
                "למחוק את התור של " + appointment.getClientName() + "?";

        new AlertDialog.Builder(getContext())
                .setTitle("מחיקה/ביטול")
                .setMessage(msg)
                .setPositiveButton("אישור", (dialog, which) -> {
                    // כאן אנחנו קוראים לפונקציה החדשה שיצרנו למטה
                    deleteAppointment(appointment);
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    // --- פונקציה חדשה: מוחקת תור ויוצרת התראה ללקוח ---
    private void deleteAppointment(Appointment appointment) {
        String safeDate = appointment.getDate().replace("/", "-");

        // 1. אם זה לקוח אמיתי (לא חסימה של המנהל), נשלח לו הודעה
        if (!"BLOCKED".equals(appointment.getType())) {
            String clientUid = appointment.getClientUid();
            if (clientUid != null && !clientUid.isEmpty()) {
                DatabaseReference notifRef = mDatabase.child("notifications").child(clientUid).push();

                String message = "שים לב: התור שלך בתאריך " + appointment.getDate() +
                        " בשעה " + appointment.getStartTime() + " בוטל על ידי הספר.";

                notifRef.setValue(message);
            }
        }

        // 2. מחיקת התור עצמו מהיומן
        mDatabase.child("appointments").child(safeDate).child(appointment.getStartTime())
                .removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(getContext(), "התור נמחק והלקוח עודכן", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
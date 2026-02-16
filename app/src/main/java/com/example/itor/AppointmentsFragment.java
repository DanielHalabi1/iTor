package com.example.itor;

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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itor.adapters.TimeSlotAdapter;
import com.example.itor.models.Appointment;
import com.example.itor.models.User; // וודא שיש לך את זה
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class AppointmentsFragment extends Fragment {

    private CalendarView calendarView;
    private TextView tvSelectedDate;
    private RecyclerView rvTimeSlots;
    private Button btnNext;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    private int selectedDuration = 15;
    private String selectedService = "";
    private String selectedTime = null;
    private String selectedDateStr = "";

    // משתנה חדש לשמירת השם האמיתי
    private String currentClientName = "לקוח";

    public AppointmentsFragment() {
        // בנאי ריק
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        if (getArguments() != null) {
            selectedDuration = getArguments().getInt("duration", 15);
            selectedService = getArguments().getString("serviceName", "");
        }
        return inflater.inflate(R.layout.fragment_appointments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // אתחול Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // שליפת השם (בצורה בטוחה)
        fetchCurrentUserName();

        // קישור לרכיבים במסך
        calendarView = view.findViewById(R.id.calendarView);
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        rvTimeSlots = view.findViewById(R.id.rvTimeSlots);
        btnNext = view.findViewById(R.id.btnNext);

        // הגדרת הגריד (כותרות רחבות, שעות צרות)
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 4);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (rvTimeSlots.getAdapter() == null) return 1;
                int type = rvTimeSlots.getAdapter().getItemViewType(position);
                return (type == TimeSlotAdapter.TYPE_HEADER) ? 4 : 1;
            }
        });
        rvTimeSlots.setLayoutManager(layoutManager);

        // הגדרת לוח שנה
        calendarView.setMinDate(System.currentTimeMillis());
        calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            selectedDateStr = dayOfMonth + "/" + (month + 1) + "/" + year;
            tvSelectedDate.setText("תאריך נבחר: " + selectedDateStr);
            selectedTime = null;
            btnNext.setEnabled(false); // חוסמים את הכפתור עד שבוחרים שעה

            loadHours(year, month, dayOfMonth);
        });

        // --- התיקון לכפתור הבא ---
        btnNext.setOnClickListener(v -> {
            if (selectedTime != null) {
                // בדיקה שהכל תקין - פותח את הדיאלוג
                showConfirmationDialog();
            } else {
                Toast.makeText(getContext(), "אנא בחר שעה", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- פונקציה חדשה לשליפת השם ---
    // פונקציה פשוטה ובטוחה יותר לשליפת השם
    private void fetchCurrentUserName() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        mDatabase.child("users").child(uid).child("fullName").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // שולפים ישירות את המחרוזת (בלי להסתבך עם מחלקת User)
                String name = snapshot.getValue(String.class);
                if (name != null && !name.isEmpty()) {
                    currentClientName = name;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // במקרה של שגיאה, נשאר עם "לקוח" כברירת מחדל
            }
        });
    }

    private void loadHours(int year, int month, int day) {
        String datePath = day + "-" + (month + 1) + "-" + year;

        mDatabase.child("appointments").child(datePath).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> bookedSlots = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    Appointment app = child.getValue(Appointment.class);
                    if (app != null) {
                        bookedSlots.add(app.getStartTime());
                        if (app.getDurationInMinutes() == 30) {
                            bookedSlots.add(add15Minutes(app.getStartTime()));
                        }
                    }
                }

                List<TimeSlotAdapter.SlotItem> morningSlots = new ArrayList<>();
                List<TimeSlotAdapter.SlotItem> noonSlots = new ArrayList<>();
                List<TimeSlotAdapter.SlotItem> lateAfternoonSlots = new ArrayList<>();

                Calendar now = Calendar.getInstance();
                Calendar slotTime = Calendar.getInstance();

                int startHour = 9;
                int endHour = 18;

                for (int h = startHour; h < endHour; h++) {
                    for (int m = 0; m < 60; m += 15) {
                        slotTime.set(year, month, day, h, m);

                        boolean isToday = (year == now.get(Calendar.YEAR) && month == now.get(Calendar.MONTH) && day == now.get(Calendar.DAY_OF_MONTH));
                        if (isToday && slotTime.before(now)) continue;

                        String currentSlot = String.format("%02d:%02d", h, m);

                        if (bookedSlots.contains(currentSlot)) continue;

                        if (selectedDuration == 30) {
                            String nextSlotToCheck = add15Minutes(currentSlot);
                            if (bookedSlots.contains(nextSlotToCheck) || (h == endHour - 1 && m == 45)) {
                                continue;
                            }
                        }

                        if (h < 12) {
                            morningSlots.add(new TimeSlotAdapter.SlotItem(currentSlot, TimeSlotAdapter.TYPE_SLOT));
                        } else if (h < 16) {
                            noonSlots.add(new TimeSlotAdapter.SlotItem(currentSlot, TimeSlotAdapter.TYPE_SLOT));
                        } else {
                            lateAfternoonSlots.add(new TimeSlotAdapter.SlotItem(currentSlot, TimeSlotAdapter.TYPE_SLOT));
                        }
                    }
                }

                List<TimeSlotAdapter.SlotItem> allItems = new ArrayList<>();

                if (!morningSlots.isEmpty()) {
                    allItems.add(new TimeSlotAdapter.SlotItem("בוקר", TimeSlotAdapter.TYPE_HEADER));
                    allItems.addAll(morningSlots);
                }
                if (!noonSlots.isEmpty()) {
                    allItems.add(new TimeSlotAdapter.SlotItem("צהריים", TimeSlotAdapter.TYPE_HEADER));
                    allItems.addAll(noonSlots);
                }
                if (!lateAfternoonSlots.isEmpty()) {
                    allItems.add(new TimeSlotAdapter.SlotItem("אחר הצהריים", TimeSlotAdapter.TYPE_HEADER));
                    allItems.addAll(lateAfternoonSlots);
                }

                TimeSlotAdapter adapter = new TimeSlotAdapter(allItems, time -> {
                    selectedTime = time;
                    btnNext.setEnabled(true);
                });
                rvTimeSlots.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "שגיאה בטעינת נתונים", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showConfirmationDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("אישור תור")
                .setMessage("האם לקבוע תור ל-" + selectedService + "\nבתאריך " + selectedDateStr + " בשעה " + selectedTime + "?")
                .setPositiveButton("אשר וקבע תור", (dialog, which) -> {
                    saveAppointmentToFirebase();
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    private String getServiceTypeConstant(String serviceName) {
        if (serviceName.contains("תספורת + זקן")) return Appointment.TYPE_FULL;
        if (serviceName.contains("זקן")) return Appointment.TYPE_BEARD;
        return Appointment.TYPE_HAIRCUT;
    }

    private String add15Minutes(String timeStr) {
        try {
            String[] parts = timeStr.split(":");
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);

            m += 15;
            if (m >= 60) {
                m -= 60;
                h += 1;
            }
            return String.format("%02d:%02d", h, m);
        } catch (Exception e) {
            return timeStr;
        }
    }

    private void saveAppointmentToFirebase() {
        if (mAuth.getCurrentUser() == null) return;

        String uid = mAuth.getCurrentUser().getUid();

        // --- כאן השינוי הגדול: אנחנו משתמשים בשם ששלפנו במקום במייל ---
        String clientName = currentClientName;

        String appointmentId = UUID.randomUUID().toString();
        String typeConstant = getServiceTypeConstant(selectedService);

        Appointment appointment = new Appointment(
                appointmentId,
                selectedDateStr,
                selectedTime,
                typeConstant,
                uid,
                clientName
        );

        String safeDate = selectedDateStr.replace("/", "-");
        DatabaseReference dateRef = mDatabase.child("appointments").child(safeDate);

        dateRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean isSlotTaken = snapshot.child(selectedTime).exists();

                if (!isSlotTaken && selectedDuration == 30) {
                    String nextSlot = add15Minutes(selectedTime);
                    if (snapshot.child(nextSlot).exists()) {
                        isSlotTaken = true;
                    }
                }

                if (isSlotTaken) {
                    Toast.makeText(getContext(), "השעה נתפסה כרגע, נסה שעה אחרת", Toast.LENGTH_LONG).show();
                    loadHours(Integer.parseInt(selectedDateStr.split("/")[2]),
                            Integer.parseInt(selectedDateStr.split("/")[1]) - 1,
                            Integer.parseInt(selectedDateStr.split("/")[0]));
                } else {
                    mDatabase.child("appointments").child(safeDate).child(selectedTime).setValue(appointment)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "התור נקבע בהצלחה!", Toast.LENGTH_LONG).show();
                                Navigation.findNavController(getView()).navigate(R.id.action_appointmentsFragment_to_myAppointmentsFragment);
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
package com.example.itor;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.itor.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterFragment extends Fragment {

    // הוספנו כאן את etConfirmPassword
    private EditText etFullName, etPhone, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLoginLink;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    public RegisterFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. אתחול Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // 2. קישור לרכיבים (כולל השדה החדש)
        etFullName = view.findViewById(R.id.etFullName);
        etPhone = view.findViewById(R.id.etPhone);
        etEmail = view.findViewById(R.id.etEmailReg);
        etPassword = view.findViewById(R.id.etPasswordReg);
        etConfirmPassword = view.findViewById(R.id.etConfirmPassword); // הקישור החדש
        btnRegister = view.findViewById(R.id.btnRegister);
        tvLoginLink = view.findViewById(R.id.tvLoginLink);

        // 3. בונוס: בדיקה ויזואלית בזמן אמת (TextWatcher)
        // ברגע שהמשתמש מקליד בשדה האימות, נבדוק אם זה תואם לסיסמה
        etConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String pass = etPassword.getText().toString();
                String confirm = s.toString();

                if (!pass.equals(confirm)) {
                    etConfirmPassword.setError("הסיסמאות אינן תואמות");
                } else {
                    etConfirmPassword.setError(null); // מנקה את השגיאה כשהכל תקין
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 4. כפתור הרשמה
        btnRegister.setOnClickListener(v -> registerUser());

        // 5. חזרה למסך התחברות
        tvLoginLink.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_registerFragment_to_loginFragment);
        });
    }

    private void registerUser() {

        String fullName = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim(); // שליפת אימות הסיסמה

        // בדיקות תקינות בסיסיות (הוספנו בדיקה שהשדה החדש לא ריק)
        if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(getContext(), "נא למלא את כל השדות", Toast.LENGTH_SHORT).show();
            return;
        }

        // בדיקה שהסיסמאות תואמות
        if (!password.equals(confirmPassword)) {
            Toast.makeText(getContext(), "הסיסמאות אינן תואמות", Toast.LENGTH_SHORT).show();
            etConfirmPassword.setError("אימות נכשל");
            return; // עוצר כאן ולא ממשיך
        }

        if (password.length() < 6) {
            Toast.makeText(getContext(), "סיסמה חייבת להכיל לפחות 6 תווים", Toast.LENGTH_SHORT).show();
            return;
        }

        // יצירת משתמש ב-Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // ההרשמה הצליחה! עכשיו נשמור את הפרטים ב-Database
                        String uid = task.getResult().getUser().getUid();

                        // יצירת אובייקט User
                        User newUser = new User(uid, fullName, phone, email);

                        // שמירה בנתיב: users -> uid
                        mDatabase.child("users").child(uid).setValue(newUser)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        Toast.makeText(getContext(), "נרשמת בהצלחה!", Toast.LENGTH_SHORT).show();

                                        // חזרה למסך ההתחברות לאחר הרשמה מוצלחת
                                        Navigation.findNavController(getView()).navigate(R.id.action_registerFragment_to_loginFragment);
                                    } else {
                                        Toast.makeText(getContext(), "נרשם אך נכשל בשמירת פרטים", Toast.LENGTH_SHORT).show();
                                    }
                                });

                    } else {
                        Toast.makeText(getContext(), "שגיאה בהרשמה: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
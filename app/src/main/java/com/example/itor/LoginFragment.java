package com.example.itor;

import android.os.Bundle;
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

import com.google.firebase.auth.FirebaseAuth;
import com.example.itor.models.User;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class LoginFragment extends Fragment {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private FirebaseAuth mAuth;

    public LoginFragment() {
        // בנאי ריק (חובה)
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // מחבר את ה-XML שיצרת לקוד הזה
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // אתחול Firebase
        mAuth = FirebaseAuth.getInstance();

        // קישור לרכיבים במסך
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        tvRegister = view.findViewById(R.id.tvRegister);

        // כפתור התחברות
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(getContext(), "נא למלא אימייל וסיסמה", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(email, password);
        });

        // נניח שיש לך כפתור/טקסט בשם tvRegister
        tvRegister.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_loginFragment_to_registerFragment);
        });
    }

    private void loginUser(String email, String password) {
        // מציג למשתמש שאנחנו עובדים
        Toast.makeText(getContext(), "מתחבר...", Toast.LENGTH_SHORT).show();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // 1. ההתחברות ל-Auth הצליחה
                        String uid = task.getResult().getUser().getUid();

                        // 2. עכשיו בודקים ב-Database מי זה המשתמש הזה
                        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);

                        userRef.get().addOnCompleteListener(dbTask -> {
                            if (dbTask.isSuccessful() && dbTask.getResult().exists()) {
                                // המרה של הנתונים לאובייקט User שלנו
                                User currentUser = dbTask.getResult().getValue(User.class);

                                if (currentUser != null) {
                                    // 3. הצומת: בדיקת תפקיד
                                    // בתוך loginUser -> בתוך ה-if של בדיקת התפקיד:

                                    if ("admin".equals(currentUser.getRole())) {
                                        // מנהל: עבור למסך ניהול
                                        Toast.makeText(getContext(), "ברוך הבא המנהל", Toast.LENGTH_SHORT).show();

                                        // ניווט באמצעות הגרף
                                        Navigation.findNavController(getView()).navigate(R.id.action_loginFragment_to_adminFragment);

                                    } else {
                                        // לקוח: עבור למסך תורים
                                        Toast.makeText(getContext(), "שלום " + currentUser.getFullName(), Toast.LENGTH_SHORT).show();

                                        // ניווט באמצעות הגרף
                                        Navigation.findNavController(getView()).navigate(R.id.action_loginFragment_to_serviceSelectionFragment);
                                    }
                                }
                            } else {
                                Toast.makeText(getContext(), "שגיאה בקריאת נתונים", Toast.LENGTH_SHORT).show();
                            }
                        });

                    } else {
                        Toast.makeText(getContext(), "שגיאה בהתחברות: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
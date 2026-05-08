package com.example.hostel;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginUsername, etLoginPassword;
    private RadioGroup rgRole;
    private RadioButton rbStudent, rbWarden;
    private Button btnLogin;
    private TextView tvGoRegister;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        etLoginUsername = findViewById(R.id.etLoginUsername);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        rgRole = findViewById(R.id.rgRole);
        rbStudent = findViewById(R.id.rbStudent);
        rbWarden = findViewById(R.id.rbWarden);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                login();
            }
        });

        tvGoRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void login() {
        String username = etLoginUsername.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = dbHelper.checkUserLogin(username, password);
        if (cursor != null && cursor.moveToFirst()) {
            String roleFromDb = cursor.getString(
                    cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ROLE));
            String name = cursor.getString(
                    cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));

            int selectedId = rgRole.getCheckedRadioButtonId();
            if (selectedId == R.id.rbWarden && !roleFromDb.equals("warden")) {
                Toast.makeText(this, "This account is not a warden.", Toast.LENGTH_SHORT).show();
                cursor.close();
                return;
            } else if (selectedId == R.id.rbStudent && !roleFromDb.equals("student")) {
                Toast.makeText(this, "This account is not a student.", Toast.LENGTH_SHORT).show();
                cursor.close();
                return;
            }

            cursor.close();
            Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

            // 🔥 Decide which screen to open
            // 🔥 Decide which screen to open
            Intent intent;
            if ("warden".equals(roleFromDb) || "warden".equalsIgnoreCase(username)) {
                Toast.makeText(this, "Opening Warden Dashboard", Toast.LENGTH_SHORT).show();
                intent = new Intent(LoginActivity.this, WardenDashboardActivity.class);
            } else {
                Toast.makeText(this, "Opening Student Dashboard", Toast.LENGTH_SHORT).show();
                intent = new Intent(LoginActivity.this, MainActivity.class);
            }

            intent.putExtra("ROLE", roleFromDb);

            // FIX: Pass the actual 'username' variable they typed in, NOT their real 'name'
            intent.putExtra("USERNAME", username);

            startActivity(intent);
            finish();
        } else {
            if (cursor != null) cursor.close();
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
        }

    }
}

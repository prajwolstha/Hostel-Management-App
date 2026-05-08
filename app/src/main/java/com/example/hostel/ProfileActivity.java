package com.example.hostel;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imgProfile;
    private TextView tvStudentName, tvCourse, tvStudentId, tvRoomNumber, tvDateJoined, tvPhone, tvEmergencyContact;
    private Button btnBackToDashboard;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 1. Initialize Views
        imgProfile = findViewById(R.id.imgProfile);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvCourse = findViewById(R.id.tvCourse);
        tvStudentId = findViewById(R.id.tvStudentId);
        tvRoomNumber = findViewById(R.id.tvRoomNumber);
        tvDateJoined = findViewById(R.id.tvDateJoined);
        tvPhone = findViewById(R.id.tvPhone);
        tvEmergencyContact = findViewById(R.id.tvEmergencyContact);
        btnBackToDashboard = findViewById(R.id.btnBackToDashboard);

        databaseHelper = new DatabaseHelper(this);

        // 2. Load the REAL Student Data
        loadStudentData();

        // 3. Set up Back Button
        btnBackToDashboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadStudentData() {
        // IMPORTANT: When you open this activity, you must pass the username via Intent!
        // Example: intent.putExtra("USERNAME", loggedInUsername);
        String loggedInUsername = getIntent().getStringExtra("USERNAME");

        // If no username was passed to this screen, show an error and stop.
        if (loggedInUsername == null || loggedInUsername.isEmpty()) {
            Toast.makeText(this, "Error: User session not found!", Toast.LENGTH_SHORT).show();
            tvStudentName.setText("Guest User");
            return;
        }

        // Ask the database for this specific user's info
        Cursor cursor = databaseHelper.getUserDetails(loggedInUsername);

        if (cursor != null && cursor.moveToFirst()) {
            // Extract the real data from the database
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
            String roomNo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROOM_NO));
            String role = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ROLE));

            // Set the REAL data to the TextViews
            tvStudentName.setText(name);
            tvStudentId.setText("Username: " + loggedInUsername);

            // Format room number nicely. If it's a warden, they might not have a room.
            if (roomNo != null && !roomNo.equals("N/A")) {
                tvRoomNumber.setText("Room No: " + roomNo);
            } else {
                tvRoomNumber.setText("Room No: Not Assigned");
            }

            // Put their role (Student/Warden) in the course field for now
            tvCourse.setText("Role: " + role.toUpperCase());

            // Since our DB doesn't have these columns yet, set them to N/A
            tvDateJoined.setText("Date Joined: N/A");
            tvPhone.setText("Phone: Please update profile");
            tvEmergencyContact.setText("Emergency: N/A");

            cursor.close();
        } else {
            Toast.makeText(this, "User details not found in database.", Toast.LENGTH_SHORT).show();
            if (cursor != null) cursor.close();
        }
    }
}
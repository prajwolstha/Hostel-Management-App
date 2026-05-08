package com.example.hostel; // Ensure this matches your package name!

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RoomActivity extends AppCompatActivity {

    private TextView tvRoomHeaderTitle, tvRoommate1, tvRoommate2;
    private Button btnMaintenance, btnBackFromRoom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room);

        // 1. Initialize Views
        tvRoomHeaderTitle = findViewById(R.id.tvRoomHeaderTitle);
        tvRoommate1 = findViewById(R.id.tvRoommate1);
        tvRoommate2 = findViewById(R.id.tvRoommate2);
        btnMaintenance = findViewById(R.id.btnMaintenance);
        btnBackFromRoom = findViewById(R.id.btnBackFromRoom);

        // 2. Load Room Data (Dummy data for now)
        loadRoomData();

        // 3. Maintenance Button Click
        btnMaintenance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Later, this could open a dialog or a new Activity to submit a complaint ticket
                Toast.makeText(RoomActivity.this, "Opening Maintenance Form...", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Back Button Click
        btnBackFromRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Returns to MainActivity
            }
        });
    }

    private void loadRoomData() {
        // TODO: Fetch from SQLite DatabaseHelper based on the logged-in student's ID
        tvRoomHeaderTitle.setText("Block B - Room 301");
        tvRoommate1.setText("1. Alex Johnson (You)");
        tvRoommate2.setText("2. Sam Smith");
    }
}
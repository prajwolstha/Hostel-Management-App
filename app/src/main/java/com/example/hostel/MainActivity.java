package com.example.hostel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    private CardView cardProfile, cardRoom, cardPayments, cardLeave, cardAbout;
    private Button btnLogout;

    // 1. We create a variable to hold the logged-in student's username
    private String loggedInUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 2. Catch the username that LoginActivity passed to us!
        loggedInUsername = getIntent().getStringExtra("USERNAME");

        cardProfile = findViewById(R.id.cardProfile);
        cardRoom = findViewById(R.id.cardRoom);
        cardPayments = findViewById(R.id.cardPayments);
        cardLeave = findViewById(R.id.cardLeave);
        cardAbout = findViewById(R.id.cardAbout);
        btnLogout = findViewById(R.id.btnLogout);

        cardProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                // 3. PASS THE USERNAME TO THE PROFILE SCREEN!
                intent.putExtra("USERNAME", loggedInUsername);
                startActivity(intent);
            }
        });

        cardRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Room Details coming soon!", Toast.LENGTH_SHORT).show();
            }
        });

        cardPayments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Payments coming soon!", Toast.LENGTH_SHORT).show();
            }
        });

        cardLeave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LeaveRequestActivity.class);
                // 4. ALSO PASS THE USERNAME TO THE LEAVE SCREEN (so the DB knows who is applying!)
                intent.putExtra("USERNAME", loggedInUsername);
                startActivity(intent);
            }
        });

        cardAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "About Hostel coming soon!", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Logging out...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Close MainActivity so user can't hit "back" to get in
            }
        });
    }
}
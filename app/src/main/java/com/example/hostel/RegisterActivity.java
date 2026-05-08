package com.example.hostel;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    // Added etPhone and etEmergency
    private EditText etName, etUsername, etPassword, etPhone, etEmergency;
    private Spinner spFloor, spRoom;
    private Button btnRegister;
    private TextView tvGoLogin;

    private DatabaseHelper dbHelper;

    private ArrayList<String> roomNumbersForSpinner = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etRegName);
        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);

        // Initialize the new fields
        etPhone = findViewById(R.id.etRegPhone);
        etEmergency = findViewById(R.id.etRegEmergency);

        spFloor = findViewById(R.id.spFloor);
        spRoom = findViewById(R.id.spRoom);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        setupFloorSpinner();

        spFloor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String floor = (String) parent.getItemAtPosition(position);
                loadRoomsForFloor(floor);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnRegister.setOnClickListener(v -> registerStudent());

        tvGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void setupFloorSpinner() {
        String[] floors = new String[]{"Select floor", "Ground Floor", "First Floor", "Second Floor", "Third Floor"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, floors);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFloor.setAdapter(adapter);
    }

    private void loadRoomsForFloor(String floor) {
        roomNumbersForSpinner.clear();
        ArrayList<String> roomLabels = new ArrayList<>();

        if (floor.equals("Select floor")) {
            roomLabels.add("Select floor first");
        } else {
            Cursor cursor = dbHelper.getAllRooms();
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String roomNo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROOM_NO));
                    int roomInt;
                    try { roomInt = Integer.parseInt(roomNo); } catch (Exception e) { continue; }

                    boolean belongsToFloor = false;
                    switch (floor) {
                        case "Ground Floor": belongsToFloor = (roomInt >= 101 && roomInt <= 105); break;
                        case "First Floor":  belongsToFloor = (roomInt >= 201 && roomInt <= 206); break;
                        case "Second Floor": belongsToFloor = (roomInt >= 301 && roomInt <= 302); break;
                        case "Third Floor":  belongsToFloor = (roomInt == 401); break;
                    }

                    if (belongsToFloor) {
                        roomNumbersForSpinner.add(roomNo);
                        roomLabels.add("Room " + roomNo);
                    }
                }
                cursor.close();
            }
            if (roomLabels.isEmpty()) roomLabels.add("No rooms added by warden");
        }

        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roomLabels);
        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRoom.setAdapter(roomAdapter);
    }

    private void registerStudent() {
        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Get data from the new fields
        String phone = etPhone.getText().toString().trim();
        String emergency = etEmergency.getText().toString().trim();

        // Generate current date automatically
        String dateJoined = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

        String selectedFloor = (String) spFloor.getSelectedItem();
        int roomPos = spRoom.getSelectedItemPosition();
        String selectedRoom = null;

        if (!roomNumbersForSpinner.isEmpty() && roomPos >= 0 && roomPos < roomNumbersForSpinner.size()) {
            selectedRoom = roomNumbersForSpinner.get(roomPos);
        }

        // Validation including the new phone fields
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(username) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedFloor.equals("Select floor") || selectedRoom == null) {
            Toast.makeText(this, "Please select a valid room", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!dbHelper.isRoomAvailable(selectedRoom)) {
            Toast.makeText(this, "Room " + selectedRoom + " is full.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Updated database call with the new parameters
        boolean ok = dbHelper.registerStudent(name, selectedRoom, username, password, phone, emergency, dateJoined);

        if (ok) {
            dbHelper.incrementRoomOccupied(selectedRoom);
            Toast.makeText(this, "Registered successfully!", Toast.LENGTH_LONG).show();
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Username already taken.", Toast.LENGTH_SHORT).show();
        }
    }
}
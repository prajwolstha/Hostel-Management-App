package com.example.hostel;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class WardenDashboardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    // View Containers
    private View sectionDashboard, sectionRooms, sectionStudents, sectionLeaves;

    // Dashboard UI
    private CardView cardManageRooms, cardManageStudents, cardLeaveApprovals, cardNotices;
    private ImageView imgLogout, btnBackFromRooms, btnBackFromStudents, btnBackFromLeaves;

    // ROOM UI
    private EditText etRoomNo, etRoomCapacity;
    private Button btnAddRoom;
    private ListView listViewRooms;

    // STUDENT UI
    private EditText etStudentName, etStudentRoom, etStudentUsername, etStudentPassword;
    private Button btnAddStudent;
    private ListView listViewStudents;

    // LEAVE UI
    private ListView listViewWardenLeaves;
    private ArrayList<HashMap<String, String>> pendingLeavesList = new ArrayList<>();
    private ArrayList<HashMap<String, String>> roomListData = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warden_dashboard);

        dbHelper = new DatabaseHelper(this);

        // --------- INITIALIZE VIEWS ---------
        sectionDashboard = findViewById(R.id.sectionDashboard);
        sectionRooms = findViewById(R.id.sectionRooms);
        sectionStudents = findViewById(R.id.sectionStudents);
        sectionLeaves = findViewById(R.id.sectionLeaves);

        cardManageRooms = findViewById(R.id.cardManageRooms);
        cardManageStudents = findViewById(R.id.cardManageStudents);
        cardLeaveApprovals = findViewById(R.id.cardLeaveApprovals);
        cardNotices = findViewById(R.id.cardNotices);

        imgLogout = findViewById(R.id.imgLogout);
        btnBackFromRooms = findViewById(R.id.btnBackFromRooms);
        btnBackFromStudents = findViewById(R.id.btnBackFromStudents);
        btnBackFromLeaves = findViewById(R.id.btnBackFromLeaves);

        etRoomNo = findViewById(R.id.etRoomNo);
        etRoomCapacity = findViewById(R.id.etRoomCapacity);
        btnAddRoom = findViewById(R.id.btnAddRoom);
        listViewRooms = findViewById(R.id.listViewRooms);

        etStudentName = findViewById(R.id.etStudentName);
        etStudentRoom = findViewById(R.id.etStudentRoom);
        etStudentUsername = findViewById(R.id.etStudentUsername);
        etStudentPassword = findViewById(R.id.etStudentPassword);
        btnAddStudent = findViewById(R.id.btnAddStudent);
        listViewStudents = findViewById(R.id.listViewStudents);

        listViewWardenLeaves = findViewById(R.id.listViewWardenLeaves);

        // --------- NAVIGATION ---------
        cardManageRooms.setOnClickListener(v -> showSection("rooms"));
        cardManageStudents.setOnClickListener(v -> showSection("students"));
        cardLeaveApprovals.setOnClickListener(v -> {
            showSection("leaves");
            loadPendingLeaves();
        });
        cardNotices.setOnClickListener(v -> Toast.makeText(this, "Notices coming soon!", Toast.LENGTH_SHORT).show());

        btnBackFromRooms.setOnClickListener(v -> showSection("dashboard"));
        btnBackFromStudents.setOnClickListener(v -> showSection("dashboard"));
        btnBackFromLeaves.setOnClickListener(v -> showSection("dashboard"));

        imgLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out securely.", Toast.LENGTH_SHORT).show();
            finish();
        });

        // --------- BUTTONS ---------
        btnAddRoom.setOnClickListener(v -> addRoom());
        btnAddStudent.setOnClickListener(v -> addStudent());

        listViewRooms.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String, String> map = roomListData.get(position);
            showEditRoomDialog(map.get("roomNoRaw"), map.get("roomCap"));
        });

        listViewWardenLeaves.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String, String> selectedLeave = pendingLeavesList.get(position);
            showApproveRejectDialog(selectedLeave.get("leave_id"), selectedLeave.get("student_name"));
        });

        loadRooms();
        loadStudents();
        showSection("dashboard");
    }

    private void showSection(String section) {
        sectionDashboard.setVisibility(View.GONE);
        sectionRooms.setVisibility(View.GONE);
        sectionStudents.setVisibility(View.GONE);
        sectionLeaves.setVisibility(View.GONE);

        if ("rooms".equals(section)) sectionRooms.setVisibility(View.VISIBLE);
        else if ("students".equals(section)) sectionStudents.setVisibility(View.VISIBLE);
        else if ("leaves".equals(section)) sectionLeaves.setVisibility(View.VISIBLE);
        else sectionDashboard.setVisibility(View.VISIBLE);
    }

    // ================== ROOM MANAGEMENT ==================
    private void addRoom() {
        String roomNo = etRoomNo.getText().toString().trim();
        String capacityStr = etRoomCapacity.getText().toString().trim();

        if (TextUtils.isEmpty(roomNo) || TextUtils.isEmpty(capacityStr)) {
            Toast.makeText(this, "Enter room number and capacity", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int capacity = Integer.parseInt(capacityStr);
            if (dbHelper.insertRoom(roomNo, capacity)) {
                Toast.makeText(this, "Room added", Toast.LENGTH_SHORT).show();
                etRoomNo.setText(""); etRoomCapacity.setText("");
                loadRooms();
            } else {
                Toast.makeText(this, "Room already exists.", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid capacity", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadRooms() {
        Cursor cursor = dbHelper.getAllRooms();
        roomListData.clear();
        ArrayList<HashMap<String, String>> list = new ArrayList<>();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String roomNo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROOM_NO));
                int cap = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROOM_CAPACITY));
                int occ = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROOM_OCCUPIED));

                HashMap<String, String> map = new HashMap<>();
                map.put("roomNoRaw", roomNo);
                map.put("roomCap", String.valueOf(cap));
                map.put("roomNumber", "Room " + roomNo);
                map.put("roomInfo", "Capacity: " + cap + " | Occupied: " + occ);
                list.add(map);
                roomListData.add(map);
            }
            cursor.close();
        }
        SimpleAdapter adapter = new SimpleAdapter(this, list, android.R.layout.simple_list_item_2,
                new String[]{"roomNumber", "roomInfo"}, new int[]{android.R.id.text1, android.R.id.text2});
        listViewRooms.setAdapter(adapter);
    }

    private void showEditRoomDialog(String oldRoomNo, String oldCapacityStr) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Room " + oldRoomNo);
        final EditText etNewRoomNo = new EditText(this); etNewRoomNo.setText(oldRoomNo);
        final EditText etNewCapacity = new EditText(this); etNewCapacity.setText(oldCapacityStr);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.addView(etNewRoomNo); layout.addView(etNewCapacity);
        builder.setView(layout);
        builder.setPositiveButton("Update", (dialog, which) -> {
            if (dbHelper.updateRoom(oldRoomNo, etNewRoomNo.getText().toString(), Integer.parseInt(etNewCapacity.getText().toString()))) {
                loadRooms();
            }
        });
        builder.setNegativeButton("Cancel", null).show();
    }

    // ================== STUDENT MANAGEMENT ==================
    private void addStudent() {
        String name = etStudentName.getText().toString().trim();
        String room = etStudentRoom.getText().toString().trim();
        String username = etStudentUsername.getText().toString().trim();
        String password = etStudentPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(room) || TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!dbHelper.isRoomAvailable(room)) {
            Toast.makeText(this, "Room " + room + " is full or doesn't exist.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate current date
        String dateJoined = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

        // Call updated 7-parameter method
        boolean ok = dbHelper.registerStudent(name, room, username, password, "N/A", "N/A", dateJoined);

        if (ok) {
            dbHelper.incrementRoomOccupied(room);
            Toast.makeText(this, "Student registered successfully!", Toast.LENGTH_SHORT).show();
            etStudentName.setText(""); etStudentRoom.setText(""); etStudentUsername.setText(""); etStudentPassword.setText("");
            loadStudents();
            loadRooms();
        } else {
            Toast.makeText(this, "Username already taken.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadStudents() {
        Cursor cursor = dbHelper.getAllStudents();
        ArrayList<HashMap<String, String>> list = new ArrayList<>();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                HashMap<String, String> map = new HashMap<>();
                map.put("name", cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
                map.put("info", "User: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_USERNAME)) + " | Room: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROOM_NO)));
                list.add(map);
            }
            cursor.close();
        }
        SimpleAdapter adapter = new SimpleAdapter(this, list, android.R.layout.simple_list_item_2,
                new String[]{"name", "info"}, new int[]{android.R.id.text1, android.R.id.text2});
        listViewStudents.setAdapter(adapter);
    }

    // ================== LEAVE MANAGEMENT ==================
    private void loadPendingLeaves() {
        Cursor cursor = dbHelper.getPendingLeaves();
        pendingLeavesList.clear();
        ArrayList<HashMap<String, String>> displayList = new ArrayList<>();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                HashMap<String, String> map = new HashMap<>();
                map.put("leave_id", cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_ID)));
                map.put("student_name", cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_USERNAME)));
                map.put("title", "Student: " + map.get("student_name"));
                map.put("subtitle", "Reason: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_REASON)));
                displayList.add(map);
                pendingLeavesList.add(map);
            }
            cursor.close();
        }
        SimpleAdapter adapter = new SimpleAdapter(this, displayList, android.R.layout.simple_list_item_2,
                new String[]{"title", "subtitle"}, new int[]{android.R.id.text1, android.R.id.text2});
        listViewWardenLeaves.setAdapter(adapter);
    }

    private void showApproveRejectDialog(String leaveId, String studentName) {
        new AlertDialog.Builder(this)
                .setTitle("Manage Leave")
                .setMessage("Action for " + studentName + "?")
                .setPositiveButton("Approve", (d, w) -> {
                    dbHelper.updateLeaveStatus(leaveId, "Approved");
                    loadPendingLeaves();
                })
                .setNegativeButton("Reject", (d, w) -> {
                    dbHelper.updateLeaveStatus(leaveId, "Rejected");
                    loadPendingLeaves();
                }).show();
    }
}
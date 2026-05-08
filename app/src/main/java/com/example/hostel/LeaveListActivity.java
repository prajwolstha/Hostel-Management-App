package com.example.hostel;

import androidx.appcompat.app.AppCompatActivity;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;

public class LeaveListActivity extends AppCompatActivity {

    private ListView listViewLeaves;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leave_list);

        listViewLeaves = findViewById(R.id.listViewLeaves);
        dbHelper = new DatabaseHelper(this);

        loadLeaves();
    }

    private void loadLeaves() {
        Cursor cursor = dbHelper.getAllLeaveRequests();

        if (cursor == null || cursor.getCount() == 0) {
            Toast.makeText(this, "No leave requests found", Toast.LENGTH_SHORT).show();
            if (cursor != null) cursor.close();
            return;
        }

        ArrayList<HashMap<String, String>> list = new ArrayList<>();

        while (cursor.moveToNext()) {

            // Fetch data from DB using our NEW column names
            String username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_USERNAME));
            String fromDate = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_DEPART));
            String toDate = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_RETURN));
            String reason = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_REASON));
            String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_STATUS));

            HashMap<String, String> map = new HashMap<>();

            // We now display the username and status on the first line
            map.put("studentInfo", "Student: " + username + "  |  Status: " + status);
            map.put("dateRange", "From: " + fromDate + "  To: " + toDate);
            map.put("reason", "Reason: " + reason);

            list.add(map);
        }

        cursor.close();

        // Mapping from HashMap keys -> XML TextViews
        String[] from = {"studentInfo", "dateRange", "reason"};
        int[] to = {R.id.tvStudentInfo, R.id.tvDates, R.id.tvReason};

        SimpleAdapter adapter = new SimpleAdapter(
                LeaveListActivity.this,
                list,
                R.layout.item_leave,
                from,
                to
        );

        listViewLeaves.setAdapter(adapter);
    }
}
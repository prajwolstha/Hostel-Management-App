package com.example.hostel;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class LeaveRequestActivity extends AppCompatActivity {

    private EditText etLeaveReason;
    private TextView tvDepartureDate, tvReturnDate;
    private Button btnSubmitLeave, btnBackFromLeave;
    private ListView listViewStudentLeaves;
    private DatabaseHelper dbHelper;

    // TODO: Replace this with the actual logged-in user's username via SharedPreferences
    private String currentUsername = "test_user";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leave_request);

        dbHelper = new DatabaseHelper(this);

        etLeaveReason = findViewById(R.id.etLeaveReason);
        tvDepartureDate = findViewById(R.id.tvDepartureDate);
        tvReturnDate = findViewById(R.id.tvReturnDate);
        btnSubmitLeave = findViewById(R.id.btnSubmitLeave);
        btnBackFromLeave = findViewById(R.id.btnBackFromLeave);
        listViewStudentLeaves = findViewById(R.id.listViewStudentLeaves);

        tvDepartureDate.setOnClickListener(v -> showDatePickerDialog(tvDepartureDate));
        tvReturnDate.setOnClickListener(v -> showDatePickerDialog(tvReturnDate));

        btnSubmitLeave.setOnClickListener(v -> {
            String reason = etLeaveReason.getText().toString().trim();
            String departure = tvDepartureDate.getText().toString();
            String returnDate = tvReturnDate.getText().toString();

            if (reason.isEmpty() || departure.equals("Select Date") || returnDate.equals("Select Date")) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isInserted = dbHelper.insertLeaveRequest(currentUsername, reason, departure, returnDate);
            if (isInserted) {
                Toast.makeText(this, "Leave Request Submitted!", Toast.LENGTH_LONG).show();
                etLeaveReason.setText("");
                tvDepartureDate.setText("Select Date");
                tvReturnDate.setText("Select Date");
                loadMyLeaves(); // Refresh the list
            } else {
                Toast.makeText(this, "Failed to submit request", Toast.LENGTH_SHORT).show();
            }
        });

        btnBackFromLeave.setOnClickListener(v -> finish());

        loadMyLeaves(); // Load existing leaves on startup
    }

    private void loadMyLeaves() {
        Cursor cursor = dbHelper.getStudentLeaves(currentUsername);
        ArrayList<HashMap<String, String>> list = new ArrayList<>();

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String reason = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_REASON));
                String dates = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_DEPART)) + " to " +
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_RETURN));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LEAVE_STATUS));

                HashMap<String, String> map = new HashMap<>();
                map.put("title", "Reason: " + reason);
                map.put("subtitle", "Dates: " + dates + " | Status: " + status);
                list.add(map);
            }
            cursor.close();
        }

        SimpleAdapter adapter = new SimpleAdapter(this, list, android.R.layout.simple_list_item_2,
                new String[]{"title", "subtitle"}, new int[]{android.R.id.text1, android.R.id.text2});
        listViewStudentLeaves.setAdapter(adapter);
    }

    private void showDatePickerDialog(final TextView targetTextView) {
        final Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                targetTextView.setText(dayOfMonth + "/" + (month + 1) + "/" + year),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
}
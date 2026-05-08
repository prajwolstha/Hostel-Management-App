package com.example.hostel; // IMPORTANT: Ensure this matches your package name!

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PaymentsActivity extends AppCompatActivity {

    private TextView tvTotalDue;
    private Button btnPayNow, btnBackFromPayments;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payments);

        // 1. Initialize Views
        tvTotalDue = findViewById(R.id.tvTotalDue);
        btnPayNow = findViewById(R.id.btnPayNow);
        btnBackFromPayments = findViewById(R.id.btnBackFromPayments);

        // 2. Load the student's payment data
        loadPaymentData();

        // 3. Set up Pay Now Button
        btnPayNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // In a real app, this would open a Payment Gateway (like Stripe, Razorpay, or PayPal)
                // or open a screen to upload a bank transfer receipt.
                Toast.makeText(PaymentsActivity.this, "Redirecting to Payment Gateway...", Toast.LENGTH_LONG).show();
            }
        });

        // 4. Set up Back Button
        btnBackFromPayments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Closes the activity and goes back to MainActivity
            }
        });
    }

    private void loadPaymentData() {
        // TODO: Fetch actual due amounts from your DatabaseHelper
        // Example: double amountDue = databaseHelper.getStudentDues(studentId);

        // Setting dummy data for testing the UI
        String currencySymbol = "$";
        String amount = "450.00";
        tvTotalDue.setText(currencySymbol + amount);
    }
}
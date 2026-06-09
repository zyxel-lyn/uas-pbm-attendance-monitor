package com.community.uaspbm.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.community.uaspbm.R;
import com.community.uaspbm.database.DatabaseHelper;
import com.community.uaspbm.model.AttendanceRecord;
import com.google.android.material.button.MaterialButton;

public class AttendanceSuccessActivity extends AppCompatActivity {
    public static final String EXTRA_ATTENDANCE_ID = "extra_attendance_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_success);

        TextView txtBack = findViewById(R.id.txtBack);
        TextView txtSuccessTitle = findViewById(R.id.txtSuccessTitle);
        TextView txtSuccessMessage = findViewById(R.id.txtSuccessMessage);
        TextView txtSuccessDateTime = findViewById(R.id.txtSuccessDateTime);
        MaterialButton btnHome = findViewById(R.id.btnHome);

        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        AttendanceRecord record = databaseHelper.getAttendanceById(getIntent().getIntExtra(EXTRA_ATTENDANCE_ID, -1));
        if (record != null) {
            String type = AttendanceRecord.TYPE_CHECK_OUT.equals(record.getAttendanceType()) ? "CHECK OUT" : "CHECK IN";
            txtSuccessTitle.setText("Absensi Berhasil");
            txtSuccessMessage.setText("Data " + type + " telah tersimpan di database");
            txtSuccessDateTime.setText(record.getAttendanceDate() + " - " + record.getAttendanceTime());
        }

        txtBack.setOnClickListener(v -> openHome());
        btnHome.setOnClickListener(v -> openHome());
    }

    private void openHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}

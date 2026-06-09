package com.community.uaspbm.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.community.uaspbm.R;
import com.community.uaspbm.database.DatabaseHelper;
import com.community.uaspbm.model.AttendanceRecord;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class AttendanceDetailActivity extends AppCompatActivity {
    public static final String EXTRA_ATTENDANCE_ID = "extra_attendance_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_detail);

        TextView txtDate = findViewById(R.id.txtDetailDate);
        TextView txtTime = findViewById(R.id.txtDetailTime);
        TextView txtType = findViewById(R.id.txtDetailType);
        TextView txtStatus = findViewById(R.id.txtDetailStatus);
        TextView txtAddress = findViewById(R.id.txtDetailAddress);
        TextView txtLatitude = findViewById(R.id.txtDetailLatitude);
        TextView txtLongitude = findViewById(R.id.txtDetailLongitude);
        TextView txtNote = findViewById(R.id.txtDetailNote);
        TextView txtBack = findViewById(R.id.txtBack);
        MaterialButton btnBack = findViewById(R.id.btnBack);

        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        AttendanceRecord record = databaseHelper.getAttendanceById(getIntent().getIntExtra(EXTRA_ATTENDANCE_ID, -1));
        if (record == null) {
            finish();
            return;
        }

        // Detail ini membantu presentasi CRUD/SQLite karena semua field record bisa ditunjukkan.
        txtDate.setText(record.getAttendanceDate());
        txtTime.setText(record.getAttendanceTime());
        txtType.setText(formatType(record.getAttendanceType()));
        txtStatus.setText(formatStatus(record.getStatus()));
        txtAddress.setText(record.getAddress());
        txtLatitude.setText(String.format(Locale.US, "%.6f", record.getLatitude()));
        txtLongitude.setText(String.format(Locale.US, "%.6f", record.getLongitude()));
        txtNote.setText(TextUtils.isEmpty(record.getNote()) ? "-" : record.getNote());

        txtBack.setOnClickListener(v -> finish());
        btnBack.setOnClickListener(v -> finish());
    }

    private String formatType(String type) {
        if (AttendanceRecord.TYPE_CHECK_OUT.equals(type)) {
            return "CHECK OUT";
        }
        return "CHECK IN";
    }

    private String formatStatus(String status) {
        if (AttendanceRecord.STATUS_LATE.equals(status)) {
            return "TERLAMBAT";
        }
        if (AttendanceRecord.STATUS_DONE.equals(status)) {
            return "SELESAI";
        }
        return "TEPAT WAKTU";
    }
}

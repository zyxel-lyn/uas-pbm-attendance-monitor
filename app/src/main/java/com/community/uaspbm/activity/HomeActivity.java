package com.community.uaspbm.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.community.uaspbm.R;
import com.community.uaspbm.adapter.AttendanceAdapter;
import com.community.uaspbm.database.DatabaseHelper;
import com.community.uaspbm.database.SessionManager;
import com.community.uaspbm.model.AttendanceRecord;
import com.community.uaspbm.model.User;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView txtGreeting;
    private TextView txtHeaderDate;
    private TextView txtClock;
    private TextView txtStatusToday;
    private TextView txtCheckInTime;
    private TextView txtCheckOutTime;
    private TextView txtStatusNote;
    private TextView txtProfileName;
    private TextView txtProfileEmail;
    private TextView txtEmptyHistory;
    private RecyclerView recyclerAttendance;
    private MaterialButton btnAttendance;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private String currentAttendanceType;

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        if (!ensureLoggedIn()) {
            return;
        }

        txtGreeting = findViewById(R.id.txtGreeting);
        txtHeaderDate = findViewById(R.id.txtHeaderDate);
        txtClock = findViewById(R.id.txtClock);
        txtStatusToday = findViewById(R.id.txtStatusToday);
        txtCheckInTime = findViewById(R.id.txtCheckInTime);
        txtCheckOutTime = findViewById(R.id.txtCheckOutTime);
        txtStatusNote = findViewById(R.id.txtStatusNote);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileEmail = findViewById(R.id.txtProfileEmail);
        txtEmptyHistory = findViewById(R.id.txtEmptyHistory);
        recyclerAttendance = findViewById(R.id.recyclerAttendance);
        ImageButton btnLogout = findViewById(R.id.btnLogout);
        btnAttendance = findViewById(R.id.btnAttendance);

        recyclerAttendance.setLayoutManager(new LinearLayoutManager(this));
        btnLogout.setOnClickListener(v -> confirmLogout());
        btnAttendance.setOnClickListener(v -> openAttendanceLocation());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!ensureLoggedIn()) {
            return;
        }
        loadDashboard();
        handler.post(clockRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockRunnable);
    }

    private void loadDashboard() {
        // Dashboard membaca status hari ini langsung dari SQLite agar tombol CHECK IN/OUT selalu akurat.
        User user = databaseHelper.getUserById(sessionManager.getUserId());
        if (user == null) {
            sessionManager.clearSession();
            ensureLoggedIn();
            return;
        }

        txtGreeting.setText("Halo, " + user.getName());
        txtProfileName.setText(user.getName());
        txtProfileEmail.setText(user.getEmail() + " - " + user.getRole());
        updateTodayStatus(user.getId());

        List<AttendanceRecord> records = databaseHelper.getAttendanceHistory(user.getId());
        txtEmptyHistory.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerAttendance.setVisibility(records.isEmpty() ? View.GONE : View.VISIBLE);
        recyclerAttendance.setAdapter(new AttendanceAdapter(records, record -> {
            Intent intent = new Intent(this, AttendanceDetailActivity.class);
            intent.putExtra(AttendanceDetailActivity.EXTRA_ATTENDANCE_ID, record.getId());
            startActivity(intent);
        }));
        updateClock();
    }

    private void updateTodayStatus(int userId) {
        AttendanceRecord checkIn = databaseHelper.getTodayCheckIn(userId);
        AttendanceRecord checkOut = databaseHelper.getTodayCheckOut(userId);

        if (checkIn == null) {
            txtStatusToday.setText("Belum Absen");
            applyStatusBadge(R.drawable.bg_status_warning, R.color.text_primary);
            txtCheckInTime.setText("-");
            txtCheckOutTime.setText("-");
            txtStatusNote.setText("Silakan CHECK IN sebelum " + DatabaseHelper.WORK_START_TIME + ".");
            currentAttendanceType = AttendanceRecord.TYPE_CHECK_IN;
            setMainButton("CHECK IN", true);
            return;
        }

        txtCheckInTime.setText(checkIn.getAttendanceTime());
        txtStatusNote.setText(formatStatus(checkIn.getStatus()));
        if (checkOut == null) {
            txtStatusToday.setText("Sudah Check In");
            applyStatusBadge(AttendanceRecord.STATUS_LATE.equals(checkIn.getStatus()) ? R.drawable.bg_status_danger : R.drawable.bg_status_success,
                    AttendanceRecord.STATUS_LATE.equals(checkIn.getStatus()) ? R.color.danger : R.color.success);
            txtCheckOutTime.setText("-");
            currentAttendanceType = AttendanceRecord.TYPE_CHECK_OUT;
            setMainButton("CHECK OUT", true);
            return;
        }

        txtStatusToday.setText("Sudah Check Out");
        applyStatusBadge(R.drawable.bg_status_success, R.color.success);
        txtCheckOutTime.setText(checkOut.getAttendanceTime());
        txtStatusNote.setText("Absensi hari ini selesai.");
        currentAttendanceType = null;
        setMainButton("ABSENSI SELESAI", false);
    }

    private void updateClock() {
        txtClock.setText(new SimpleDateFormat("hh:mm a", Locale.US).format(new Date()));
        txtHeaderDate.setText(new SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.US).format(new Date()));
    }

    private void openAttendanceLocation() {
        if (currentAttendanceType == null) {
            return;
        }
        Intent intent = new Intent(this, AttendanceLocationActivity.class);
        intent.putExtra(AttendanceLocationActivity.EXTRA_ATTENDANCE_TYPE, currentAttendanceType);
        startActivity(intent);
    }

    private void setMainButton(String label, boolean enabled) {
        btnAttendance.setText(label);
        btnAttendance.setEnabled(enabled);
        btnAttendance.setAlpha(enabled ? 1f : 0.55f);
    }

    private void applyStatusBadge(int backgroundRes, int textColorRes) {
        txtStatusToday.setBackgroundResource(backgroundRes);
        txtStatusToday.setTextColor(ContextCompat.getColor(this, textColorRes));
    }

    private String formatStatus(String status) {
        if (AttendanceRecord.STATUS_LATE.equals(status)) {
            return "Terlambat";
        }
        if (AttendanceRecord.STATUS_DONE.equals(status)) {
            return "Selesai";
        }
        return "Tepat Waktu";
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout?")
                .setMessage("Keluar dari Attendance Monitor?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.clearSession();
                    Intent intent = new Intent(this, LandingActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private boolean ensureLoggedIn() {
        if (sessionManager.isLoggedIn()) {
            return true;
        }

        Intent intent = new Intent(this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        return false;
    }
}

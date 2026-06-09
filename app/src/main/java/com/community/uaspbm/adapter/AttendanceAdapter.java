package com.community.uaspbm.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.community.uaspbm.R;
import com.community.uaspbm.model.AttendanceRecord;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {
    private final List<AttendanceRecord> records;
    private final OnAttendanceClickListener listener;

    public AttendanceAdapter(List<AttendanceRecord> records, OnAttendanceClickListener listener) {
        this.records = records;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        AttendanceRecord record = records.get(position);

        // Data riwayat absensi berasal dari SQLite dan dipakai untuk demo detail absensi.
        holder.txtDate.setText(formatDate(record.getAttendanceDate()));
        holder.txtTime.setText(record.getAttendanceTime());
        holder.txtType.setText(formatType(record.getAttendanceType()));
        holder.txtStatus.setText(formatStatus(record.getStatus()));
        holder.txtAddress.setText(shortAddress(record.getAddress()));
        applyStatusStyle(holder.itemView.getContext(), holder.txtStatus, record.getStatus());

        if (TextUtils.isEmpty(record.getNote())) {
            holder.txtNote.setVisibility(View.GONE);
        } else {
            holder.txtNote.setVisibility(View.VISIBLE);
            holder.txtNote.setText("Catatan: " + record.getNote());
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAttendanceClick(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return records.size();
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

    private void applyStatusStyle(Context context, TextView badge, String status) {
        if (AttendanceRecord.STATUS_LATE.equals(status)) {
            badge.setBackgroundResource(R.drawable.bg_status_danger);
            badge.setTextColor(ContextCompat.getColor(context, R.color.danger));
        } else if (AttendanceRecord.STATUS_DONE.equals(status)) {
            badge.setBackgroundResource(R.drawable.bg_status_success);
            badge.setTextColor(ContextCompat.getColor(context, R.color.success));
        } else {
            badge.setBackgroundResource(R.drawable.bg_status_warning);
            badge.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        }
    }

    private String shortAddress(String address) {
        if (TextUtils.isEmpty(address)) {
            return "Alamat tidak tersedia";
        }
        return address;
    }

    private String formatDate(String date) {
        try {
            SimpleDateFormat source = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat target = new SimpleDateFormat("EEE, dd MMMM yyyy", Locale.US);
            return target.format(source.parse(date));
        } catch (ParseException | NullPointerException e) {
            return date;
        }
    }

    public interface OnAttendanceClickListener {
        void onAttendanceClick(AttendanceRecord record);
    }

    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView txtDate;
        TextView txtTime;
        TextView txtType;
        TextView txtStatus;
        TextView txtAddress;
        TextView txtNote;

        AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtTime = itemView.findViewById(R.id.txtTime);
            txtType = itemView.findViewById(R.id.txtType);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtAddress = itemView.findViewById(R.id.txtAddress);
            txtNote = itemView.findViewById(R.id.txtNote);
        }
    }
}

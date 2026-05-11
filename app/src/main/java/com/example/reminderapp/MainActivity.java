package com.example.reminderapp;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reminderapp.adapter.ReminderAdapter;
import com.example.reminderapp.data.ReminderDatabase;
import com.example.reminderapp.model.Reminder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ReminderAdapter.OnReminderClickListener {

    private TextView tvClock, tvDate, tvTotalCount, tvDoneCount, tvPendingCount;
    private TextView btnFilterAll, btnFilterActive, btnFilterDone;
    private EditText etTitle, etDate, etTime, etCategory;
    private RadioGroup rgPriority;
    private Button btnAddReminder;
    private RecyclerView rvReminders;
    private ReminderAdapter adapter;
    private ReminderDatabase db;
    private Handler clockHandler = new Handler();
    private String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        db = ReminderDatabase.getInstance(this);
        setupRecyclerView();
        startClock();
        loadData();

        etDate.setOnClickListener(v -> showDatePicker());
        etTime.setOnClickListener(v -> showTimePicker());
        btnAddReminder.setOnClickListener(v -> addReminder());

        btnFilterAll.setOnClickListener(v -> { currentFilter = "ALL"; updateFilterUI(); loadData(); });
        btnFilterActive.setOnClickListener(v -> { currentFilter = "ACTIVE"; updateFilterUI(); loadData(); });
        btnFilterDone.setOnClickListener(v -> { currentFilter = "DONE"; updateFilterUI(); loadData(); });
    }

    private void initViews() {
        tvClock = findViewById(R.id.tvClock);
        tvDate = findViewById(R.id.tvDate);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvDoneCount = findViewById(R.id.tvDoneCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterActive = findViewById(R.id.btnFilterActive);
        btnFilterDone = findViewById(R.id.btnFilterDone);
        etTitle = findViewById(R.id.etTitle);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        etCategory = findViewById(R.id.etCategory);
        rgPriority = findViewById(R.id.rgPriority);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        rvReminders = findViewById(R.id.rvReminders);
    }

    private void updateFilterUI() {
        btnFilterAll.setTextColor(getColor(R.color.text_gray));
        btnFilterAll.setBackground(null);
        btnFilterActive.setTextColor(getColor(R.color.text_gray));
        btnFilterActive.setBackground(null);
        btnFilterDone.setTextColor(getColor(R.color.text_gray));
        btnFilterDone.setBackground(null);

        TextView selected = btnFilterAll;
        if (currentFilter.equals("ACTIVE")) selected = btnFilterActive;
        else if (currentFilter.equals("DONE")) selected = btnFilterDone;

        selected.setTextColor(getColor(R.color.neon_cyan));
        selected.setBackground(getDrawable(R.drawable.border_cyan));
    }

    private void setupRecyclerView() {
        adapter = new ReminderAdapter(new ArrayList<>(), this);
        rvReminders.setLayoutManager(new LinearLayoutManager(this));
        rvReminders.setAdapter(adapter);
    }

    private void startClock() {
        clockHandler.post(new Runnable() {
            @Override
            public void run() {
                Calendar cal = Calendar.getInstance();
                SimpleDateFormat timeFormat = new SimpleDateFormat("HH : mm : ss", Locale.getDefault());
                SimpleDateFormat dateFormat = new SimpleDateFormat("EEE dd MMM yyyy", Locale.getDefault());
                tvClock.setText(timeFormat.format(cal.getTime()));
                tvDate.setText(dateFormat.format(cal.getTime()).toUpperCase());
                clockHandler.postDelayed(this, 1000);
            }
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            etDate.setText(String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, dayOfMonth));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            etTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
    }

    private void addReminder() {
        String title = etTitle.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String category = etCategory.getText().toString().trim();

        if (title.isEmpty() || date.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = rgPriority.getCheckedRadioButtonId();
        String priority = "LOW";
        if (checkedId == R.id.rbMed) priority = "MED";
        else if (checkedId == R.id.rbHigh) priority = "HIGH";

        Reminder reminder = new Reminder(title, date, time, category, priority, false);
        db.reminderDao().insert(reminder);

        scheduleAlarm(title, date, time);
        
        etTitle.setText("");
        etDate.setText("");
        etTime.setText("");
        etCategory.setText("");
        
        loadData();
        Toast.makeText(this, "Reminder Added", Toast.LENGTH_SHORT).show();
    }

    private void scheduleAlarm(String title, String date, String time) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        try {
            Date reminderDate = sdf.parse(date + " " + time);
            if (reminderDate != null) {
                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                Intent intent = new Intent(this, ReminderReceiver.class);
                intent.putExtra("msg", title);

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this,
                        (int) System.currentTimeMillis(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderDate.getTime(), pendingIntent);
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderDate.getTime(), pendingIntent);
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void loadData() {
        List<Reminder> reminders;
        if (currentFilter.equals("ACTIVE")) {
            reminders = db.reminderDao().getActiveReminders();
        } else if (currentFilter.equals("DONE")) {
            reminders = db.reminderDao().getDoneReminders();
        } else {
            reminders = db.reminderDao().getAllReminders();
        }
        adapter.setReminders(reminders);
        
        tvTotalCount.setText(String.valueOf(db.reminderDao().getTotalCount()));
        tvDoneCount.setText(String.valueOf(db.reminderDao().getCompletedCount()));
        tvPendingCount.setText(String.valueOf(db.reminderDao().getPendingCount()));
    }

    @Override
    public void onDeleteClick(Reminder reminder) {
        db.reminderDao().delete(reminder);
        loadData();
    }

    @Override
    public void onStatusChange(Reminder reminder, boolean isCompleted) {
        reminder.setCompleted(isCompleted);
        db.reminderDao().update(reminder);
        loadData();
    }
}

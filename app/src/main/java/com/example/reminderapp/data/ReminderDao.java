package com.example.reminderapp.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.reminderapp.model.Reminder;

import java.util.List;

@Dao
public interface ReminderDao {
    @Insert
    void insert(Reminder reminder);

    @Update
    void update(Reminder reminder);

    @Delete
    void delete(Reminder reminder);

    @Query("SELECT * FROM reminders ORDER BY id DESC")
    List<Reminder> getAllReminders();

    @Query("SELECT * FROM reminders WHERE isCompleted = 0 ORDER BY id DESC")
    List<Reminder> getActiveReminders();

    @Query("SELECT * FROM reminders WHERE isCompleted = 1 ORDER BY id DESC")
    List<Reminder> getDoneReminders();

    @Query("SELECT COUNT(*) FROM reminders")
    int getTotalCount();

    @Query("SELECT COUNT(*) FROM reminders WHERE isCompleted = 1")
    int getCompletedCount();

    @Query("SELECT COUNT(*) FROM reminders WHERE isCompleted = 0")
    int getPendingCount();
}

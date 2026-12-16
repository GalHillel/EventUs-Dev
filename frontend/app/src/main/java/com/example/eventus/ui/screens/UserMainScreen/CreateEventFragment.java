package com.example.eventus.ui.screens.UserMainScreen;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.eventus.R;
import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.model.UserEvent;
import com.example.eventus.databinding.FragmentCreateEventBinding;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.common.Dates;
import com.example.eventus.ui.common.Fields;
import com.example.eventus.ui.screens.EventDetails.EventDetailsActivity;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

/** The form of an event. Without arguments it publishes a new one, with {@link #edit} it changes an existing one. */
public class CreateEventFragment extends Fragment {
    private static final String EVENT = "event";
    private static final String DATE = "date";

    private FragmentCreateEventBinding binding;
    @Nullable
    private UserEvent edited;
    @Nullable
    private Date date;

    public CreateEventFragment() {
        super(R.layout.fragment_create_event);
    }

    public static CreateEventFragment edit(UserEvent event) {
        CreateEventFragment fragment = new CreateEventFragment();
        Bundle args = new Bundle();
        args.putSerializable(EVENT, event);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateEventBinding.bind(view);
        edited = getArguments() == null ? null : (UserEvent) getArguments().getSerializable(EVENT);
        if (edited != null) {
            binding.title.setVisibility(View.GONE);
            binding.subtitle.setVisibility(View.GONE);
            binding.privateRow.setVisibility(View.GONE);
            binding.saveButton.setText(R.string.save_changes);
        }
        if (edited != null && savedInstanceState == null) {
            binding.eventName.setText(edited.getName());
            binding.eventLocation.setText(edited.getLocation());
            binding.eventDescription.setText(edited.getDescription());
            setDate(edited.getDate());
        } else if (savedInstanceState != null && savedInstanceState.containsKey(DATE)) {
            setDate(new Date(savedInstanceState.getLong(DATE)));
        }

        Fields.clearErrorsOnEdit(binding.eventNameLayout, binding.eventDateLayout, binding.eventLocationLayout);
        binding.eventDate.setOnClickListener(v -> pickDay());
        binding.eventDateLayout.setEndIconOnClickListener(v -> pickDay());
        binding.saveButton.setOnClickListener(v -> save());
    }

    private void setDate(Date newDate) {
        date = newDate;
        binding.eventDate.setText(Dates.when(newDate, new Date()));
    }

    private void pickDay() {
        Calendar shown = Calendar.getInstance();
        if (date != null) {
            shown.setTime(date);
        } else {
            shown.add(Calendar.DAY_OF_MONTH, 1);
        }
        // The picker works with midnight in UTC, the rest of the app with local time.
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(shown.get(Calendar.YEAR), shown.get(Calendar.MONTH), shown.get(Calendar.DAY_OF_MONTH));
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.pick_date)
                .setSelection(utc.getTimeInMillis())
                .setCalendarConstraints(new CalendarConstraints.Builder().setValidator(DateValidatorPointForward.now()).build())
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            utc.setTimeInMillis(selection);
            shown.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH));
            pickTime(shown);
        });
        picker.show(getParentFragmentManager(), "day");
    }

    private void pickTime(Calendar day) {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTitleText(R.string.pick_time)
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setInputMode(MaterialTimePicker.INPUT_MODE_CLOCK)
                .setHour(date == null ? 19 : day.get(Calendar.HOUR_OF_DAY))
                .setMinute(date == null ? 0 : day.get(Calendar.MINUTE))
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            day.set(Calendar.HOUR_OF_DAY, picker.getHour());
            day.set(Calendar.MINUTE, picker.getMinute());
            day.set(Calendar.SECOND, 0);
            day.set(Calendar.MILLISECOND, 0);
            setDate(day.getTime());
        });
        picker.show(getParentFragmentManager(), "time");
    }

    private void save() {
        String name = Fields.text(binding.eventName);
        String location = Fields.text(binding.eventLocation);
        boolean valid = Fields.check(binding.eventNameLayout, name.length() < 3 ? R.string.name_short_event : null)
                & Fields.check(binding.eventDateLayout, date == null || !date.after(new Date()) ? R.string.pick_date_error : null)
                & Fields.check(binding.eventLocationLayout, location.length() < 2 ? R.string.field_required : null);
        if (!valid) {
            return;
        }
        Map<String, Object> fields = new HashMap<>();
        fields.put("name", name);
        fields.put("location", location);
        fields.put("date", Dates.iso(date));
        fields.put("description", Fields.text(binding.eventDescription));
        setBusy(true);
        if (edited == null) {
            fields.put("isPrivate", binding.privateSwitch.isChecked());
            Async.run(getViewLifecycleOwner(), () -> Database.addEvent(fields), this::onPublished, this::onFailed);
        } else {
            Async.run(getViewLifecycleOwner(), () -> {
                Database.editEvent(edited.getId(), fields);
                return null;
            }, done -> requireActivity().finish(), this::onFailed);
        }
    }

    private void onPublished(UserEvent event) {
        ((UserMainActivity) requireActivity()).openTab(R.id.myevents);
        EventDetailsActivity.openNew(requireContext(), event.getId());
    }

    private void onFailed(String error) {
        setBusy(false);
        ((BaseActivity) requireActivity()).toast(error);
    }

    private void setBusy(boolean busy) {
        binding.progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
        binding.saveButton.setEnabled(!busy);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        if (date != null) {
            state.putLong(DATE, date.getTime());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

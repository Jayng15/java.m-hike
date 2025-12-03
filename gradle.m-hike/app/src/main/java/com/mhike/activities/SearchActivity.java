package com.mhike.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.DatePicker;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mhike.R;

import java.util.Calendar;

public class SearchActivity extends BaseActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_LOCATION = "extra_location";
    public static final String EXTRA_DATE = "extra_date";
    public static final String EXTRA_LENGTH = "extra_length";

    private TextInputEditText inputName;
    private TextInputEditText inputLocation;
    private TextInputEditText inputDate;
    private TextInputEditText inputLength;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        inputName = findViewById(R.id.inputName);
        inputLocation = findViewById(R.id.inputLocation);
        inputDate = findViewById(R.id.inputDate);
        inputLength = findViewById(R.id.inputLength);

        // Date picker trigger on date input field click
        inputDate.setOnClickListener(v -> showDatePicker());

        // Clear button - reset all fields
        MaterialButton btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v -> clearAllFields());

        // Search button
        MaterialButton btnSearch = findViewById(R.id.btnSearch);
        btnSearch.setOnClickListener(v -> {
            boolean anyFilter = hasText(inputName) || hasText(inputLocation) || hasText(inputDate) || hasText(inputLength);
            if (!anyFilter) {
                android.widget.Toast.makeText(this, R.string.msg_enter_filter, android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, SearchResultsActivity.class);
            intent.putExtra(EXTRA_NAME, inputName.getText().toString().trim());
            intent.putExtra(EXTRA_LOCATION, inputLocation.getText().toString().trim());
            intent.putExtra(EXTRA_DATE, inputDate.getText().toString().trim());
            intent.putExtra(EXTRA_LENGTH, inputLength.getText().toString().trim());
            startActivity(intent);
        });
    }

    private void clearAllFields() {
        inputName.setText("");
        inputLocation.setText("");
        inputDate.setText("");
        inputLength.setText("");
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int y = calendar.get(Calendar.YEAR);
        int m = calendar.get(Calendar.MONTH);
        int d = calendar.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog.OnDateSetListener listener = (DatePicker view, int year, int month, int dayOfMonth) -> {
            String formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
            inputDate.setText(formatted);
        };
        new DatePickerDialog(this, listener, y, m, d).show();
    }

    private boolean hasText(TextInputEditText editText) {
        return editText.getText() != null && !editText.getText().toString().trim().isEmpty();
    }
}

package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etFirstText, etSecondText;
    private Button btnSaveData, btnLoadData;
    private ListView listViewRecords;

    private DatabaseReference databaseReference;
    private List<RecordModel> recordList;
    private RecordAdapter recordAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase Database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("Records");

        // Initialize UI components
        etFirstText = findViewById(R.id.etFirstText);
        etSecondText = findViewById(R.id.etSecondText);
        btnSaveData = findViewById(R.id.btnSaveData);
        btnLoadData = findViewById(R.id.btnLoadData);
        listViewRecords = findViewById(R.id.listViewRecords);

        recordList = new ArrayList<>();
        recordAdapter = new RecordAdapter(this, recordList);
        listViewRecords.setAdapter(recordAdapter);

        // SAVE DATA button click listener
        btnSaveData.setOnClickListener(v -> saveData());

        // LOAD DATA button click listener
        btnLoadData.setOnClickListener(v -> loadData());
    }

    private void saveData() {
        String firstText = etFirstText.getText().toString().trim();
        String secondText = etSecondText.getText().toString().trim();

        if (TextUtils.isEmpty(firstText)) {
            etFirstText.setError("First text is required");
            etFirstText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(secondText)) {
            etSecondText.setError("Second text is required");
            etSecondText.requestFocus();
            return;
        }

        String id = databaseReference.push().getKey();
        if (id == null) {
            Toast.makeText(this, "Failed to generate record ID", Toast.LENGTH_SHORT).show();
            return;
        }

        RecordModel record = new RecordModel(id, firstText, secondText);

        databaseReference.child(id).setValue(record)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Data saved successfully!", Toast.LENGTH_SHORT).show();
                        etFirstText.setText("");
                        etSecondText.setText("");
                        // Reload data after saving
                        loadData();
                    } else {
                        String errorMessage = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(MainActivity.this, "Failed to save data: " + errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadData() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Clear existing records to prevent duplication
                recordList.clear();

                if (snapshot.exists() && snapshot.getChildrenCount() > 0) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        RecordModel record = dataSnapshot.getValue(RecordModel.class);
                        if (record != null) {
                            recordList.add(record);
                        }
                    }
                    recordAdapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "Records loaded successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    recordAdapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "No records found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

package com.example.myapplicationproject;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplicationproject.model.DefineResponse;
import com.example.myapplicationproject.model.DefinitionItem;
import com.example.myapplicationproject.repository.DefineRepository;

public class MainActivity extends AppCompatActivity {

    // Ganti sesuai target: Android Emulator -> http://10.0.2.2:8080/
    private static final String BASE_URL = "http://10.0.2.2:8080/";

    private EditText etTerm;
    private Button btnSearch;
    private TextView tvResult;
    private DefineRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTerm = findViewById(R.id.etTerm);
        btnSearch = findViewById(R.id.btnSearch);
        tvResult = findViewById(R.id.tvResult);

        repository = new DefineRepository(BASE_URL);

        btnSearch.setOnClickListener(v -> performSearch());
    }

    private void performSearch() {
        String term = etTerm.getText().toString();
        btnSearch.setEnabled(false);
        tvResult.setText("Mencari...");

        repository.searchTerm(term, new DefineRepository.DefinitionCallback() {
            @Override
            public void onSuccess(DefineResponse data) {
                if (isFinishing() || isDestroyed()) return;
                btnSearch.setEnabled(true);

                if (data.results == null || data.results.isEmpty()) {
                    tvResult.setText("Tidak ada definisi untuk \"" + data.term + "\".");
                    return;
                }

                StringBuilder sb = new StringBuilder();
                for (DefinitionItem item : data.results) {
                    if (item.flagged) {
                        sb.append("[FLAGGED] (").append(item.source).append(") ")
                                .append(item.term).append("\n\n");
                        continue;
                    }

                    sb.append("[").append(item.source).append("] ").append(item.term);
                    if (item.partOfSpeech != null) {
                        sb.append(" (").append(item.partOfSpeech).append(")");
                    }
                    sb.append("\nDefinisi: ").append(item.definition).append("\n");

                    if (item.example != null) {
                        sb.append("Contoh: ").append(item.example).append("\n");
                    }
                    if (item.sourceUrl != null) {
                        sb.append("Sumber: ").append(item.sourceUrl).append("\n");
                    }
                    sb.append("\n");
                }

                tvResult.setText(sb.toString().trim());
            }

            @Override
            public void onError(int httpStatus, String message) {
                if (isFinishing() || isDestroyed()) return;
                btnSearch.setEnabled(true);
                tvResult.setText("Error (" + httpStatus + "): " + message);
            }
        });
    }
}
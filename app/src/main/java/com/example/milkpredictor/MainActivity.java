package com.example.milkpredictor;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.milkpredictor.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private MilkPrediction predictor;

    // Yem input alanları
    private TextInputEditText vetchInput;
    private TextInputEditText alfalfaInput;
    private TextInputEditText sainfoinInput;
    private TextInputEditText oatInput;
    private TextInputEditText triticaleInput;
    private TextInputEditText cornSilageInput;
    private TextInputEditText italianRyegrassInput;

    // Model için özellikler (8 özellik)
    // Sıralama:
    // 0: improvedBreedInput (improved / kültür ineği)
    // 1: crossbredInput (melez)
    // 2: indigenousInput (yerli)
    // 3: forageInput (yem üretimi - otomatik hesaplanacak)
    // 4: temperatureInput (ortalama sıcaklık)
    // 5: sunshineInput (güneşlenme süresi)
    // 6: precipitationDaysInput (yağışlı gün sayısı)
    // 7: precipitationInput (yağış miktarı)
    private TextInputEditText[] inputFields = new TextInputEditText[8];

    private MaterialButton calculateButton;
    private TextView tvResult;
    private MaterialCardView resultCard;
    private ProgressBar progressBar;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Yem input alanlarını bağla
        vetchInput = findViewById(R.id.vetchInput);
        alfalfaInput = findViewById(R.id.alfalfaInput);
        sainfoinInput = findViewById(R.id.sainfoinInput);
        oatInput = findViewById(R.id.oatInput);
        triticaleInput = findViewById(R.id.triticaleInput);
        cornSilageInput = findViewById(R.id.cornSilageInput);
        italianRyegrassInput = findViewById(R.id.italianRyegrassInput);

        // Model input alanlarını bağla
        inputFields[0] = findViewById(R.id.improvedBreedInput);
        inputFields[1] = findViewById(R.id.crossbredInput);
        inputFields[2] = findViewById(R.id.indigenousInput);
        inputFields[3] = findViewById(R.id.forageInput); // Otomatik hesaplanacak
        inputFields[4] = findViewById(R.id.temperatureInput);
        inputFields[5] = findViewById(R.id.sunshineInput);
        inputFields[6] = findViewById(R.id.precipitationDaysInput);
        inputFields[7] = findViewById(R.id.precipitationInput);

        calculateButton = findViewById(R.id.calculateButton);
        tvResult = findViewById(R.id.resultTextView);
        resultCard = findViewById(R.id.resultCard);
        progressBar = findViewById(R.id.progressBar);

        // Başlangıçta sonuç kartı gizli
        resultCard.setVisibility(View.GONE);

        // Yem input alanlarına TextWatcher ekle
        setupForageTextWatchers();

        // Modeli arka planda yükle
        loadModelAsync();

        calculateButton.setOnClickListener(v -> makePredictionAsync());
    }

    private void setupForageTextWatchers() {
        List<TextInputEditText> forageInputs = new ArrayList<>();
        forageInputs.add(vetchInput);
        forageInputs.add(alfalfaInput);
        forageInputs.add(sainfoinInput);
        forageInputs.add(oatInput);
        forageInputs.add(triticaleInput);
        forageInputs.add(cornSilageInput);
        forageInputs.add(italianRyegrassInput);

        TextWatcher forageWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                calculateForageTotal();
            }
        };

        for (TextInputEditText editText : forageInputs) {
            editText.addTextChangedListener(forageWatcher);
        }
    }

    private void calculateForageTotal() {
        double total = 0.0;

        // Her bir yem miktarını topla
        total += parseDouble(vetchInput.getText() != null ? vetchInput.getText().toString() : "");
        total += parseDouble(alfalfaInput.getText() != null ? alfalfaInput.getText().toString() : "");
        total += parseDouble(sainfoinInput.getText() != null ? sainfoinInput.getText().toString() : "");
        total += parseDouble(oatInput.getText() != null ? oatInput.getText().toString() : "");
        total += parseDouble(triticaleInput.getText() != null ? triticaleInput.getText().toString() : "");
        total += parseDouble(cornSilageInput.getText() != null ? cornSilageInput.getText().toString() : "");
        total += parseDouble(italianRyegrassInput.getText() != null ? italianRyegrassInput.getText().toString() : "");

        // Toplamı forageInput alanına yaz
        if (inputFields[3] != null) {
            inputFields[3].setText(String.format("%.2f", total));
        }
    }

    private double parseDouble(String value) {
        try {
            if (value == null || value.trim().isEmpty()) {
                return 0.0;
            }
            // Virgül nokta dönüşümü
            String normalized = value.replace(',', '.');
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void loadModelAsync() {
        // UI göstergelerini ayarla
        setUiBusy(true);

        executor.submit(() -> {
            try {
                predictor = new MilkPrediction(MainActivity.this);
                // model başarılı yüklendi
                mainHandler.post(() -> {
                    setUiBusy(false);
                    Toast.makeText(MainActivity.this, "Model loaded", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                // model yüklenemedi -> kullanıcıyı uyar ve aktiviteyi kapat
                mainHandler.post(() -> {
                    setUiBusy(false);
                    Toast.makeText(MainActivity.this, "Model failed to load: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    private void makePredictionAsync() {
        // Önce temel inputları kontrol et (forage hariç)
        for (int i = 0; i < inputFields.length; i++) {
            // Forage input'u (indeks 3) atla, çünkü otomatik hesaplanıyor
            if (i == 3) continue;

            String raw = inputFields[i].getText() == null ? "" : inputFields[i].getText().toString().trim();
            if (raw.isEmpty()) {
                Toast.makeText(this, "Fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Forage input'u kontrol et (otomatik hesaplanmış olmalı)
        String forageRaw = inputFields[3].getText() == null ? "" : inputFields[3].getText().toString().trim();
        if (forageRaw.isEmpty()) {
            Toast.makeText(this, "Please enter at least one feed amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Features dizisini oluştur
        final float[] features = new float[8];

        for (int i = 0; i < inputFields.length; i++) {
            String raw = inputFields[i].getText() == null ? "" : inputFields[i].getText().toString().trim();
            // Kullanıcı ',' kullanmış olabilir; normalize et
            String normalized = raw.replace(',', '.');

            try {
                features[i] = Float.parseFloat(normalized);
            } catch (NumberFormatException nfe) {
                Toast.makeText(this, "Invalid number format: " + raw, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Model hazır değilse uyar
        if (predictor == null) {
            Toast.makeText(this, "The model has not been loaded yet. Please wait.", Toast.LENGTH_SHORT).show();
            return;
        }

        // UI'ı meşgul moduna al (progress göster)
        setUiBusy(true);
        resultCard.setVisibility(View.GONE);

        // Tahmini arka planda çalıştır
        executor.submit(() -> {
            try {
                final float prediction = predictor.predict(features);

                // Sonucu UI thread'te göster
                mainHandler.post(() -> {
                    setUiBusy(false);
                    tvResult.setText(String.format("%.2f", prediction));
                    resultCard.setVisibility(View.VISIBLE);
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    setUiBusy(false);
                    Toast.makeText(MainActivity.this, "Prediction error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setUiBusy(boolean busy) {
        mainHandler.post(() -> {
            progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
            calculateButton.setEnabled(!busy);

            // Sadece model input alanlarını disable/enable yap
            for (TextInputEditText et : inputFields) {
                et.setEnabled(!busy);
            }

            // Yem input alanlarını da disable/enable yap
            if (vetchInput != null) vetchInput.setEnabled(!busy);
            if (alfalfaInput != null) alfalfaInput.setEnabled(!busy);
            if (sainfoinInput != null) sainfoinInput.setEnabled(!busy);
            if (oatInput != null) oatInput.setEnabled(!busy);
            if (triticaleInput != null) triticaleInput.setEnabled(!busy);
            if (cornSilageInput != null) cornSilageInput.setEnabled(!busy);
            if (italianRyegrassInput != null) italianRyegrassInput.setEnabled(!busy);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (predictor != null) {
                predictor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        executor.shutdownNow();
    }
}
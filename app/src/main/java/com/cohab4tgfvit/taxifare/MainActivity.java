package com.cohab4tgfvit.taxifare;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBaseFare, editTextDistance;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTaxiFareResult;
    private String resultText = "";

    // (Optional) Set a default per-km rate. Adjust if needed.
    private final double PER_KM_RATE = 1.5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBaseFare = findViewById(R.id.editTextBaseFare);
        editTextDistance = findViewById(R.id.editTextDistance);
        btnCalculate = findViewById(R.id.btnCalculateTaxiFare);
        btnCopy = findViewById(R.id.btnCopyTaxiFare);
        btnShare = findViewById(R.id.btnShareTaxiFare);
        btnReset = findViewById(R.id.btnResetTaxiFare);
        resultCard = findViewById(R.id.resultCardTaxiFare);
        textTaxiFareResult = findViewById(R.id.textTaxiFareResult);

        resultCard.setVisibility(View.VISIBLE);
        textTaxiFareResult.setText("Estimated fare will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTaxiFare();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateTaxiFare() {
        String baseStr = editTextBaseFare.getText().toString().trim();
        String distStr = editTextDistance.getText().toString().trim();

        if (baseStr.isEmpty() || distStr.isEmpty()) {
            Toast.makeText(this, "Enter both base fare and distance.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double base = Double.parseDouble(baseStr);
            double distance = Double.parseDouble(distStr);

            if (base < 0 || distance < 0) {
                resultText = "Values must be greater than zero.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double fare = base + (distance * PER_KM_RATE);
                resultText = "Estimated Fare: " + String.format("%.2f", fare);
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textTaxiFareResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textTaxiFareResult.setText("Estimated fare will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TaxiFare Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBaseFare.setText("");
        editTextDistance.setText("");
        resultText = "";
        textTaxiFareResult.setText("Estimated fare will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
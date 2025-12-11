package com.example.cardrop;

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
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPrice, editTextAgeYears;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textCarDropResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.00");
    private static final double YEARLY_DEPRECIATION = 0.15; // 15% per year

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPrice = findViewById(R.id.editTextPrice);
        editTextAgeYears = findViewById(R.id.editTextAgeYears);
        btnCalc = findViewById(R.id.btnCalculateCarDrop);
        btnCopy = findViewById(R.id.btnCopyCarDrop);
        btnShare = findViewById(R.id.btnShareCarDrop);
        btnReset = findViewById(R.id.btnResetCarDrop);
        resultCard = findViewById(R.id.resultCardCarDrop);
        textCarDropResult = findViewById(R.id.textCarDropResult);

        resultCard.setVisibility(View.VISIBLE);
        textCarDropResult.setText("Approx current value will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCarDrop();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateCarDrop() {
        String priceStr = editTextPrice.getText().toString().trim();
        String ageStr = editTextAgeYears.getText().toString().trim();

        if (priceStr.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Enter price and age years.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double price = Double.parseDouble(priceStr);
            int age = Integer.parseInt(ageStr);

            if (price < 0 || age < 0) {
                Toast.makeText(this, "Price and age must be non-negative.", Toast.LENGTH_SHORT).show();
                return;
            }

            double currentValue = price * Math.pow(1 - YEARLY_DEPRECIATION, age);
            resultText = "Approx current value: " + format.format(currentValue);
            textCarDropResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CarDrop Result", resultText);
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
        editTextPrice.setText("");
        editTextAgeYears.setText("");
        resultText = "";
        textCarDropResult.setText("Approx current value will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
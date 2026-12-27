package com.example.calculator;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextView tvResult, tvHistory;
    private String currentInput = "";
    private double firstValue = Double.NaN;
    private char currentAction;
    private final DecimalFormat df = new DecimalFormat("#.##########", DecimalFormatSymbols.getInstance(Locale.US));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);
        setClickListeners();
    }

    private void setClickListeners() {
        int[] numIds = {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot, R.id.btnDoubleZero
        };

        for (int id : numIds) {
            findViewById(id).setOnClickListener(v -> {
                String token = ((Button) v).getText().toString();
                if (".".equals(token)) {
                    if (currentInput.contains(".")) return;
                    currentInput = currentInput.isEmpty() ? "0." : currentInput + ".";
                } else if ("00".equals(token)) {
                    if (currentInput.isEmpty() || "0".equals(currentInput)) {
                        currentInput = "0";
                    } else {
                        currentInput += "00";
                    }
                } else {
                    if ("0".equals(currentInput)) {
                        currentInput = token;
                    } else {
                        currentInput += token;
                    }
                }
                tvResult.setText(currentInput);
            });
        }

        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            if (!currentInput.isEmpty()) {
                try {
                    double val = Double.parseDouble(currentInput) / 100.0;
                    currentInput = df.format(val);
                    tvResult.setText(currentInput);
                } catch (NumberFormatException ignored) {
                }
            }
        });

        findViewById(R.id.btnAC).setOnClickListener(v -> {
            currentInput = "";
            firstValue = Double.NaN;
            tvResult.setText("0");
            tvHistory.setText("");
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (!currentInput.isEmpty()) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                tvResult.setText(currentInput.isEmpty() ? "0" : currentInput);
            }
        });

        findViewById(R.id.btnPlus).setOnClickListener(v -> prepareCalc('+'));
        findViewById(R.id.btnMinus).setOnClickListener(v -> prepareCalc('-'));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> prepareCalc('×'));
        findViewById(R.id.btnDivide).setOnClickListener(v -> prepareCalc('÷'));
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculate());
    }

    private void prepareCalc(char action) {
        if (!currentInput.isEmpty()) {
            try {
                firstValue = Double.parseDouble(currentInput);
                currentAction = action;
                tvHistory.setText(df.format(firstValue) + " " + action);
                currentInput = "";
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private void calculate() {
        if (!Double.isNaN(firstValue) && !currentInput.isEmpty()) {
            try {
                double secondValue = Double.parseDouble(currentInput);
                double result = 0;
                if (currentAction == '+') result = firstValue + secondValue;
                else if (currentAction == '-') result = firstValue - secondValue;
                else if (currentAction == '×') result = firstValue * secondValue;
                else if (currentAction == '÷') {
                    if (secondValue == 0) {
                        tvResult.setText("Error");
                        currentInput = "";
                        firstValue = Double.NaN;
                        return;
                    }
                    result = firstValue / secondValue;
                }
                String formatted = df.format(result);
                tvHistory.setText(df.format(firstValue) + " " + currentAction + " " + currentInput + " =");
                tvResult.setText(formatted);
                currentInput = formatted;
                firstValue = Double.NaN;
            } catch (NumberFormatException ignored) {
            }
        }
    }
}

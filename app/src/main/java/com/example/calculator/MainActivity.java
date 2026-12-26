package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult, tvHistory;
    private String currentInput = "";
    private String calculationHistory = "";
    private double firstValue = Double.NaN;
    private char currentAction;
    private DecimalFormat decimalFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        decimalFormat = new DecimalFormat("#.##########");

        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);

        setNumberButtonListeners();
        setOperatorButtonListeners();
    }

    private void setNumberButtonListeners() {
        int[] numberButtonIds = {
                R.id.btn0, R.id.btn00, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8,
                R.id.btn9, R.id.btnDot
        };

        View.OnClickListener listener = v -> {
            Button button = (Button) v;
            currentInput += button.getText().toString();
            tvResult.setText(currentInput);
        };

        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(listener);
        }

        // AC (All Clear)
        findViewById(R.id.btnAC).setOnClickListener(v -> {
            currentInput = "";
            calculationHistory = "";
            firstValue = Double.NaN;
            tvResult.setText("0");
            tvHistory.setText("");
        });

        // Backspace
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (currentInput.length() > 0) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                tvResult.setText(currentInput.isEmpty() ? "0" : currentInput);
            }
        });
    }

    private void setOperatorButtonListeners() {
        findViewById(R.id.btnPlus).setOnClickListener(v -> computeOperation('+'));
        findViewById(R.id.btnMinus).setOnClickListener(v -> computeOperation('-'));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> computeOperation('×'));
        findViewById(R.id.btnDivide).setOnClickListener(v -> computeOperation('÷'));

        // Percentage
        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            if (!currentInput.isEmpty()) {
                double val = Double.parseDouble(currentInput) / 100.0;
                currentInput = decimalFormat.format(val);
                tvResult.setText(currentInput);
            }
        });

        // Equals
        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            computeCalculation();
            currentAction = ' ';
        });
    }

    private void computeOperation(char action) {
        if (!Double.isNaN(firstValue)) {
            computeCalculation();
        } else if (!currentInput.isEmpty()) {
            firstValue = Double.parseDouble(currentInput);
        }
        currentAction = action;
        calculationHistory = decimalFormat.format(firstValue) + " " + currentAction;
        tvHistory.setText(calculationHistory);
        currentInput = "";
    }

    private void computeCalculation() {
        if (!Double.isNaN(firstValue) && !currentInput.isEmpty()) {
            double secondValue = Double.parseDouble(currentInput);
            calculationHistory = decimalFormat.format(firstValue) + " " + currentAction + " " + currentInput;

            switch (currentAction) {
                case '+':
                    firstValue = firstValue + secondValue;
                    break;
                case '-':
                    firstValue = firstValue - secondValue;
                    break;
                case '×':
                    firstValue = firstValue * secondValue;
                    break;
                case '÷':
                    if (secondValue == 0) {
                        tvResult.setText("Error");
                        firstValue = Double.NaN;
                        currentInput = "";
                        return;
                    } else {
                        firstValue = firstValue / secondValue;
                    }
                    break;
            }

            String resultStr = decimalFormat.format(firstValue);
            tvHistory.setText(calculationHistory + " =");
            tvResult.setText(resultStr);
            currentInput = resultStr;
            firstValue = Double.NaN;
        }
    }
}

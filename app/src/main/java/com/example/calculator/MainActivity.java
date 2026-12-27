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
    private String historyText = "";
    private double firstValue = Double.NaN;
    private char currentAction;
    private DecimalFormat df = new DecimalFormat("#.##########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);

        setClickListeners();
    }

    private void setClickListeners() {
        int[] numIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot, R.id.btnDoubleZero};
        View.OnClickListener numListener = v -> {
            Button b = (Button) v;
            currentInput += b.getText().toString();
            tvResult.setText(currentInput);
        };
        for (int id : numIds) findViewById(id).setOnClickListener(numListener);

        findViewById(R.id.btnAC).setOnClickListener(v -> {
            currentInput = ""; firstValue = Double.NaN; tvResult.setText("0"); tvHistory.setText("");
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (currentInput.length() > 0) {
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
            firstValue = Double.parseDouble(currentInput);
            currentAction = action;
            tvHistory.setText(df.format(firstValue) + " " + action);
            currentInput = "";
        }
    }

    private void calculate() {
        if (!Double.isNaN(firstValue) && !currentInput.isEmpty()) {
            double secondValue = Double.parseDouble(currentInput);
            double result = 0;
            if (currentAction == '+') result = firstValue + secondValue;
            else if (currentAction == '-') result = firstValue - secondValue;
            else if (currentAction == '×') result = firstValue * secondValue;
            else if (currentAction == '÷') result = firstValue / secondValue;

            tvHistory.setText(df.format(firstValue) + " " + currentAction + " " + currentInput + " =");
            tvResult.setText(df.format(result));
            currentInput = df.format(result);
            firstValue = Double.NaN;
        }
    }
}

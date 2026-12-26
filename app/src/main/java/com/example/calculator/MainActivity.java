package com.example.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        final EditText et1 = findViewById(R.id.num1);
        final EditText et2 = findViewById(R.id.num2);
        final Button btn = findViewById(R.id.btn_add);
        final TextView res = findViewById(R.id.result);

        btn.setOnClickListener(v -> {
            try {
                double n1 = Double.parseDouble(et1.getText().toString());
                double n2 = Double.parseDouble(et2.getText().toString());
                res.setText("Result: " + (n1 + n2));
            } catch (Exception e) {
                Toast.makeText(this, "Please enter numbers", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

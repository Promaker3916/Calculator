package com.example.calculator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult, tvHistory, tvConverterTitle, tvConverterOutput, tvRateMeta;
    private View layoutCalcMode, layoutConverterMode, layoutScientificKeys, panelConverterTool;
    private Button tabBasic, tabScientific, tabConverter, btnRadDeg;
    private Spinner spFromUnit, spToUnit;
    private EditText etConverterInput;

    private String expr = "";
    private boolean isDegrees = true;
    private String activeCategory = "Currency";
    private double cachedUsdToInr = 85.0;

    private final DecimalFormat df = new DecimalFormat("#.######", DecimalFormatSymbols.getInstance(Locale.US));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);
        layoutCalcMode = findViewById(R.id.layoutCalcMode);
        layoutConverterMode = findViewById(R.id.layoutConverterMode);
        layoutScientificKeys = findViewById(R.id.layoutScientificKeys);

        tabBasic = findViewById(R.id.tabBasic);
        tabScientific = findViewById(R.id.tabScientific);
        tabConverter = findViewById(R.id.tabConverter);
        btnRadDeg = findViewById(R.id.btnRadDeg);

        panelConverterTool = findViewById(R.id.panelConverterTool);
        tvConverterTitle = findViewById(R.id.tvConverterTitle);
        spFromUnit = findViewById(R.id.spFromUnit);
        spToUnit = findViewById(R.id.spToUnit);
        etConverterInput = findViewById(R.id.etConverterInput);
        tvConverterOutput = findViewById(R.id.tvConverterOutput);
        tvRateMeta = findViewById(R.id.tvRateMeta);

        SharedPreferences prefs = getSharedPreferences("calc_prefs", MODE_PRIVATE);
        cachedUsdToInr = Double.longBitsToDouble(
                prefs.getLong("usd_inr", Double.doubleToLongBits(85.0)));

        setupTabs();
        setupKeypad();
        setupConverter();
    }

    private void setupTabs() {
        tabBasic.setOnClickListener(v -> selectTab(0));
        tabScientific.setOnClickListener(v -> selectTab(1));
        tabConverter.setOnClickListener(v -> selectTab(2));
        selectTab(0);
    }

    private void selectTab(int index) {
        tabBasic.setBackgroundResource(index == 0 ? R.drawable.bg_card_rounded : android.R.color.transparent);
        tabScientific.setBackgroundResource(index == 1 ? R.drawable.bg_card_rounded : android.R.color.transparent);
        tabConverter.setBackgroundResource(index == 2 ? R.drawable.bg_card_rounded : android.R.color.transparent);

        layoutCalcMode.setVisibility(index == 2 ? View.GONE : View.VISIBLE);
        layoutConverterMode.setVisibility(index == 2 ? View.VISIBLE : View.GONE);
        layoutScientificKeys.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
    }

    private void setupKeypad() {
        int[] appendIds = {
            R.id.btn0, R.id.btnDoubleZero, R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot, R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide,
            R.id.btnLParen, R.id.btnRParen, R.id.btnPow, R.id.btnFact
        };
        for (int id : appendIds) {
            findViewById(id).setOnClickListener(v -> {
                expr += ((Button) v).getText().toString();
                tvResult.setText(expr);
            });
        }

        findViewById(R.id.btnPi).setOnClickListener(v -> appendToken(df.format(Math.PI)));
        findViewById(R.id.btnE).setOnClickListener(v -> appendToken(df.format(Math.E)));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> appendToken("sqrt("));
        findViewById(R.id.btnSin).setOnClickListener(v -> appendToken("sin("));
        findViewById(R.id.btnCos).setOnClickListener(v -> appendToken("cos("));
        findViewById(R.id.btnTan).setOnClickListener(v -> appendToken("tan("));
        findViewById(R.id.btnLog).setOnClickListener(v -> appendToken("log("));
        findViewById(R.id.btnLn).setOnClickListener(v -> appendToken("ln("));

        btnRadDeg.setOnClickListener(v -> {
            isDegrees = !isDegrees;
            btnRadDeg.setText(isDegrees ? "deg" : "rad");
        });

        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            expr += "/100";
            tvResult.setText(expr);
        });

        findViewById(R.id.btnAC).setOnClickListener(v -> {
            expr = "";
            tvResult.setText("0");
            tvHistory.setText("");
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (!expr.isEmpty()) {
                expr = expr.substring(0, expr.length() - 1);
                tvResult.setText(expr.isEmpty() ? "0" : expr);
            }
        });

        findViewById(R.id.btnEquals).setOnClickListener(v -> evaluateExpression());
    }

    private void appendToken(String token) {
        expr += token;
        tvResult.setText(expr);
    }

    private void evaluateExpression() {
        if (expr.trim().isEmpty()) return;
        try {
            String normalized = expr
                    .replace("×", "*")
                    .replace("÷", "/")
                    .replaceAll("(\\d+)!", "fact($1)");
            double res = new ExpressionParser(normalized, isDegrees).parse();
            String formatted = df.format(res);
            tvHistory.setText(expr + "=" + formatted);
            tvResult.setText(formatted);
            expr = formatted;
        } catch (Exception e) {
            tvResult.setText("Error");
        }
    }

    private void setupConverter() {
        findViewById(R.id.catCurrency).setOnClickListener(v -> openCategory("Currency", new String[]{"USD", "INR", "EUR"}));
        findViewById(R.id.catLength).setOnClickListener(v -> openCategory("Length", new String[]{"m", "km", "mi", "ft"}));
        findViewById(R.id.catWeight).setOnClickListener(v -> openCategory("Weight", new String[]{"kg", "g", "lb", "oz"}));
        findViewById(R.id.catTemp).setOnClickListener(v -> openCategory("Temperature", new String[]{"C", "F", "K"}));
        findViewById(R.id.catBase).setOnClickListener(v -> openCategory("Number system", new String[]{"DEC", "BIN", "OCT", "HEX"}));

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { convertNow(); }
            @Override public void afterTextChanged(Editable s) {}
        };
        etConverterInput.addTextChangedListener(watcher);

        AdapterView.OnItemSelectedListener spinListener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) { convertNow(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
        spFromUnit.setOnItemSelectedListener(spinListener);
        spToUnit.setOnItemSelectedListener(spinListener);
    }

    private void openCategory(String title, String[] units) {
        activeCategory = title;
        tvConverterTitle.setText(title);
        panelConverterTool.setVisibility(View.VISIBLE);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, units);
        spFromUnit.setAdapter(adapter);
        spToUnit.setAdapter(adapter);
        if (units.length > 1) spToUnit.setSelection(1);

        if ("Currency".equals(title)) {
            fetchUsdToInrRate();
        } else {
            tvRateMeta.setText("");
        }
        convertNow();
    }

    private void convertNow() {
        String raw = etConverterInput.getText().toString().trim();
        if (raw.isEmpty()) {
            tvConverterOutput.setText("0");
            return;
        }
        String from = String.valueOf(spFromUnit.getSelectedItem());
        String to = String.valueOf(spToUnit.getSelectedItem());

        try {
            if ("Number system".equals(activeCategory)) {
                int radixIn = radixOf(from);
                int radixOut = radixOf(to);
                long val = Long.parseLong(raw, radixIn);
                tvConverterOutput.setText(Long.toString(val, radixOut).toUpperCase(Locale.US));
                return;
            }

            double val = Double.parseDouble(raw);
            double out;
            if ("Currency".equals(activeCategory)) {
                double usd = "USD".equals(from) ? val : ("INR".equals(from) ? val / cachedUsdToInr : val * 1.08);
                out = "USD".equals(to) ? usd : ("INR".equals(to) ? usd * cachedUsdToInr : usd / 1.08);
            } else if ("Length".equals(activeCategory)) {
                double meters = val * lengthToMeters(from);
                out = meters / lengthToMeters(to);
            } else if ("Weight".equals(activeCategory)) {
                double kg = val * weightToKg(from);
                out = kg / weightToKg(to);
            } else {
                double c = "C".equals(from) ? val : ("F".equals(from) ? (val - 32) * 5.0 / 9.0 : val - 273.15);
                out = "C".equals(to) ? c : ("F".equals(to) ? c * 9.0 / 5.0 + 32 : c + 273.15);
            }
            tvConverterOutput.setText(df.format(out));
        } catch (Exception e) {
            tvConverterOutput.setText("Invalid");
        }
    }

    private int radixOf(String u) {
        if ("BIN".equals(u)) return 2;
        if ("OCT".equals(u)) return 8;
        if ("HEX".equals(u)) return 16;
        return 10;
    }

    private double lengthToMeters(String u) {
        if ("km".equals(u)) return 1000.0;
        if ("mi".equals(u)) return 1609.344;
        if ("ft".equals(u)) return 0.3048;
        return 1.0;
    }

    private double weightToKg(String u) {
        if ("g".equals(u)) return 0.001;
        if ("lb".equals(u)) return 0.45359237;
        if ("oz".equals(u)) return 0.0283495231;
        return 1.0;
    }

    private void fetchUsdToInrRate() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL("https://open.er-api.com/v6/latest/USD").openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                Matcher m = Pattern.compile("\"INR\"\\s*:\\s*([0-9.]+)").matcher(sb.toString());
                if (m.find()) {
                    double rate = Double.parseDouble(m.group(1));
                    cachedUsdToInr = rate;
                    String stamp = new SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.US).format(new Date());
                    getSharedPreferences("calc_prefs", MODE_PRIVATE)
                            .edit()
                            .putLong("usd_inr", Double.doubleToLongBits(rate))
                            .putString("usd_inr_time", stamp)
                            .apply();
                    runOnUiThread(() -> {
                        tvRateMeta.setText("Last updated: " + stamp + " (1 USD = " + rate + " INR)");
                        convertNow();
                    });
                }
            } catch (Exception ignored) {
                String cachedTime = getSharedPreferences("calc_prefs", MODE_PRIVATE).getString("usd_inr_time", "cached");
                runOnUiThread(() -> tvRateMeta.setText("Offline/cached rate (" + cachedTime + ")"));
            }
        });
    }

    private static class ExpressionParser {
        private final String s;
        private final boolean deg;
        private int pos = -1, ch;

        ExpressionParser(String s, boolean deg) {
            this.s = s.replaceAll("\\s+", "");
            this.deg = deg;
        }

        void nextChar() { ch = (++pos < s.length()) ? s.charAt(pos) : -1; }

        double parse() {
            nextChar();
            double x = parseExpression();
            if (pos < s.length()) throw new RuntimeException("Unexpected: " + (char) ch);
            return x;
        }

        double parseExpression() {
            double x = parseTerm();
            while (true) {
                if (ch == '+') { nextChar(); x += parseTerm(); }
                else if (ch == '-') { nextChar(); x -= parseTerm(); }
                else return x;
            }
        }

        double parseTerm() {
            double x = parseFactor();
            while (true) {
                if (ch == '*') { nextChar(); x *= parseFactor(); }
                else if (ch == '/') { nextChar(); x /= parseFactor(); }
                else return x;
            }
        }

        double parseFactor() {
            if (ch == '+') { nextChar(); return parseFactor(); }
            if (ch == '-') { nextChar(); return -parseFactor(); }

            double x;
            int startPos = this.pos;
            if (ch == '(') {
                nextChar();
                x = parseExpression();
                if (ch == ')') nextChar();
            } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                x = Double.parseDouble(s.substring(startPos, this.pos));
            } else if (ch >= 'a' && ch <= 'z') {
                while (ch >= 'a' && ch <= 'z') nextChar();
                String func = s.substring(startPos, this.pos);
                x = parseFactor();
                double arg = (deg && (func.equals("sin") || func.equals("cos") || func.equals("tan")))
                        ? Math.toRadians(x) : x;
                switch (func) {
                    case "sqrt": x = Math.sqrt(x); break;
                    case "sin": x = Math.sin(arg); break;
                    case "cos": x = Math.cos(arg); break;
                    case "tan": x = Math.tan(arg); break;
                    case "log": x = Math.log10(x); break;
                    case "ln": x = Math.log(x); break;
                    case "fact": x = factorial((int) x); break;
                    default: throw new RuntimeException("Unknown: " + func);
                }
            } else {
                throw new RuntimeException("Unexpected: " + (char) ch);
            }

            if (ch == '^') {
                nextChar();
                x = Math.pow(x, parseFactor());
            }
            return x;
        }

        private double factorial(int n) {
            if (n < 0) return Double.NaN;
            double r = 1;
            for (int i = 2; i <= n; i++) r *= i;
            return r;
        }
    }
}

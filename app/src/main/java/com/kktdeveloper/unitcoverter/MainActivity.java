package com.kktdeveloper.unitcoverter;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    // ─── Views ─────────────────────────────────────────────────────────────────
    private ScrollView scrollView;
    private LinearLayout cardLength, cardWeight, cardTemperature;
    private TextView tvSectionLabel;
    private EditText etInputValue;
    private Spinner spinnerFrom, spinnerTo;
    private Button btnConvert;
    private ImageButton btnSwap;
    private LinearLayout resultContainer;
    private TextView tvResult, tvResultUnit, tvFormula;

    // ─── State ─────────────────────────────────────────────────────────────────
    private UnitCategory currentCategory = UnitCategory.LENGTH;
    private final DecimalFormat df = new DecimalFormat("#.########");

    // ─── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupCategoryCards();
        loadCategory(UnitCategory.LENGTH);
        setupConvertButton();
        setupSwapButton();
    }

    // ─── View Binding ──────────────────────────────────────────────────────────

    private void bindViews() {
        scrollView      = findViewById(R.id.scrollView);
        cardLength      = findViewById(R.id.cardLength);
        cardWeight      = findViewById(R.id.cardWeight);
        cardTemperature = findViewById(R.id.cardTemperature);
        tvSectionLabel  = findViewById(R.id.tvSectionLabel);
        etInputValue    = findViewById(R.id.etInputValue);
        spinnerFrom     = findViewById(R.id.spinnerFrom);
        spinnerTo       = findViewById(R.id.spinnerTo);
        btnConvert      = findViewById(R.id.btnConvert);
        btnSwap         = findViewById(R.id.btnSwap);
        resultContainer = findViewById(R.id.resultContainer);
        tvResult        = findViewById(R.id.tvResult);
        tvResultUnit    = findViewById(R.id.tvResultUnit);
        tvFormula       = findViewById(R.id.tvFormula);
    }

    // ─── Category Cards ────────────────────────────────────────────────────────

    private void setupCategoryCards() {
        cardLength.setOnClickListener(v -> {
            animateCardPress(v);
            loadCategory(UnitCategory.LENGTH);
        });
        cardWeight.setOnClickListener(v -> {
            animateCardPress(v);
            loadCategory(UnitCategory.WEIGHT);
        });
        cardTemperature.setOnClickListener(v -> {
            animateCardPress(v);
            loadCategory(UnitCategory.TEMPERATURE);
        });
    }

    private void loadCategory(UnitCategory category) {
        currentCategory = category;
        resultContainer.setVisibility(View.GONE);
        etInputValue.setText("");

        String[] units;
        String label;

        switch (category) {
            case WEIGHT:
                units = ConverterEngine.WEIGHT_UNITS;
                label = "WEIGHT CONVERTER";
                highlightCard(cardWeight);
                break;
            case TEMPERATURE:
                units = ConverterEngine.TEMP_UNITS;
                label = "TEMPERATURE CONVERTER";
                highlightCard(cardTemperature);
                break;
            default: // LENGTH
                units = ConverterEngine.LENGTH_UNITS;
                label = "LENGTH CONVERTER";
                highlightCard(cardLength);
                break;
        }

        tvSectionLabel.setText(label);
        loadSpinners(units);
    }

    private void highlightCard(LinearLayout selected) {
        float dim = 0.55f;
        cardLength.setAlpha(dim);
        cardWeight.setAlpha(dim);
        cardTemperature.setAlpha(dim);
        selected.setAlpha(1.0f);
        animateCardPress(selected);
    }

    // ─── Spinners ──────────────────────────────────────────────────────────────

    private void loadSpinners(String[] units) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, R.layout.spinner_item, units);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);

        // Default: From=0, To=1
        spinnerFrom.setSelection(0);
        spinnerTo.setSelection(Math.min(1, units.length - 1));

        // Auto-convert on spinner change
        AdapterView.OnItemSelectedListener autoConvert = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (!TextUtils.isEmpty(etInputValue.getText())) performConversion();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        spinnerFrom.setOnItemSelectedListener(autoConvert);
        spinnerTo.setOnItemSelectedListener(autoConvert);
    }

    // ─── Convert ───────────────────────────────────────────────────────────────

    private void setupConvertButton() {
        btnConvert.setOnClickListener(v -> {
            animateButtonPress(v);
            performConversion();
        });
    }

    private void performConversion() {
        String rawInput = etInputValue.getText().toString().trim();

        if (TextUtils.isEmpty(rawInput)) {
            Toast.makeText(this, getString(R.string.invalid_input), Toast.LENGTH_SHORT).show();
            return;
        }

        double inputValue;
        try {
            inputValue = Double.parseDouble(rawInput);
        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.invalid_input), Toast.LENGTH_SHORT).show();
            return;
        }

        int fromIdx = spinnerFrom.getSelectedItemPosition();
        int toIdx   = spinnerTo.getSelectedItemPosition();

        double result;
        String toUnitLabel;
        String[] units;

        switch (currentCategory) {
            case WEIGHT:
                result = ConverterEngine.convertWeight(inputValue, fromIdx, toIdx);
                units = ConverterEngine.WEIGHT_UNITS;
                break;
            case TEMPERATURE:
                result = ConverterEngine.convertTemperature(inputValue, fromIdx, toIdx);
                units = ConverterEngine.TEMP_UNITS;
                break;
            default:
                result = ConverterEngine.convertLength(inputValue, fromIdx, toIdx);
                units = ConverterEngine.LENGTH_UNITS;
                break;
        }

        toUnitLabel = units[toIdx];
        String formula = ConverterEngine.getFormula(currentCategory, fromIdx, toIdx, inputValue, result);

        showResult(result, toUnitLabel, formula);
    }

    private void showResult(double result, String unitLabel, String formula) {
        String formatted = formatResult(result);
        tvResult.setText(formatted);
        tvResultUnit.setText(unitLabel);
        tvFormula.setText(formula);

        if (resultContainer.getVisibility() == View.GONE) {
            resultContainer.setVisibility(View.VISIBLE);
            resultContainer.setAlpha(0f);
            resultContainer.setTranslationY(30f);
            resultContainer.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(350)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        scrollToResult();
    }

    private void scrollToResult() {
        scrollView.post(() -> scrollView.smoothScrollTo(0, resultContainer.getBottom()));
    }

    private String formatResult(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "—";
        if (value == Math.floor(value) && !Double.isInfinite(value) && Math.abs(value) < 1e10) {
            return String.valueOf((long) value);
        }
        return df.format(value);
    }

    // ─── Swap ──────────────────────────────────────────────────────────────────

    private void setupSwapButton() {
        btnSwap.setOnClickListener(v -> {
            int fromPos = spinnerFrom.getSelectedItemPosition();
            int toPos   = spinnerTo.getSelectedItemPosition();
            spinnerFrom.setSelection(toPos);
            spinnerTo.setSelection(fromPos);

            // Rotate animation
            ObjectAnimator rotate = ObjectAnimator.ofFloat(v, "rotation", 0f, 180f);
            rotate.setDuration(300);
            rotate.setInterpolator(new DecelerateInterpolator());
            rotate.start();

            if (!TextUtils.isEmpty(etInputValue.getText())) performConversion();
        });
    }

    // ─── Animations ────────────────────────────────────────────────────────────

    private void animateCardPress(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.95f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.95f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(200);
        set.start();
    }

    private void animateButtonPress(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.97f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.97f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(150);
        set.start();
    }
}
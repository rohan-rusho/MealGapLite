package co.com.aashriyatechnology.payselle;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText editTextLastMealTime;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textMealGapLiteResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextLastMealTime = findViewById(R.id.editTextLastMealTime);
        btnCalculate = findViewById(R.id.btnCalculateMealGapLite);
        btnCopy = findViewById(R.id.btnCopyMealGapLite);
        btnShare = findViewById(R.id.btnShareMealGapLite);
        btnReset = findViewById(R.id.btnResetMealGapLite);
        resultCard = findViewById(R.id.resultCardMealGapLite);
        textMealGapLiteResult = findViewById(R.id.textMealGapLiteResult);

        resultCard.setVisibility(View.VISIBLE);
        textMealGapLiteResult.setText("Time since last meal will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateMealGapLite());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateMealGapLite() {
        String mealStr = editTextLastMealTime.getText().toString().trim();

        if (mealStr.isEmpty()) {
            Toast.makeText(this, "Enter last meal time.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String[] mealParts = mealStr.split(":");
            if (mealParts.length != 2)
                throw new Exception();

            int mealHour = Integer.parseInt(mealParts[0]);
            int mealMin = Integer.parseInt(mealParts[1]);

            if (mealHour < 0 || mealHour > 23 || mealMin < 0 || mealMin > 59) {
                resultText = "Use HH:mm 24h format.";
            } else {
                Calendar now = Calendar.getInstance();
                int nowHour = now.get(Calendar.HOUR_OF_DAY);
                int nowMin = now.get(Calendar.MINUTE);

                int mealTotal = mealHour * 60 + mealMin;
                int nowTotal = nowHour * 60 + nowMin;
                int diff = nowTotal - mealTotal;
                if (diff < 0) diff += 1440; // Wrap to next day if meal was yesterday

                int hours = diff / 60;
                int minutes = diff % 60;
                resultText = "Time Since Last Meal: " + hours + "h " + minutes + "m";
            }

            textMealGapLiteResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Time Since Last Meal:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Time Since Last Meal:") ? View.VISIBLE : View.GONE);

        } catch (Exception e) {
            resultText = "Enter time as HH:mm (e.g., 14:20)";
            textMealGapLiteResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Time Since Last Meal:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MealGapLite Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Time Since Last Meal:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextLastMealTime.setText("");
        resultText = "";
        textMealGapLiteResult.setText("Time since last meal will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
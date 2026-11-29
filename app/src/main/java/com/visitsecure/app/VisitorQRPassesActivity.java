package com.visitsecure.app;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import org.json.JSONArray;
import org.json.JSONObject;

public class VisitorQRPassesActivity extends AppCompatActivity {

    TextView tvTotal, tvEmpty, tvBack;
    LinearLayout llPasses;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_qr_passes);

        tvBack = findViewById(R.id.tvVisitorQRBack);
        tvTotal = findViewById(R.id.tvVisitorQRTotal);
        tvEmpty = findViewById(R.id.tvVisitorQREmpty);
        llPasses = findViewById(R.id.llVisitorQRPasses);

        userId = getIntent().getIntExtra("user_id", 0);

        tvBack.setOnClickListener(v -> finish());

        if (userId <= 0) {
            Toast.makeText(this, "Visitor information not found.",
                    Toast.LENGTH_LONG).show();
            tvEmpty.setVisibility(android.view.View.VISIBLE);
            return;
        }

        loadQrPasses();
    }

    private void loadQrPasses() {

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.VISITOR_QR_PASSES_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (!response.optBoolean("success")) {
                                showEmpty(response.optString(
                                        "message",
                                        "Unable to load QR passes."
                                ));
                                return;
                            }

                            JSONArray passes =
                                    response.optJSONArray("passes");

                            llPasses.removeAllViews();

                            int total = passes == null ? 0 : passes.length();

                            tvTotal.setText("Approved Passes: " + total);

                            if (total == 0) {
                                showEmpty("No approved QR passes available yet.");
                                return;
                            }

                            tvEmpty.setVisibility(android.view.View.GONE);

                            for (int i = 0; i < total; i++) {
                                JSONObject pass = passes.optJSONObject(i);

                                if (pass != null) {
                                    addPassCard(pass);
                                }
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showEmpty("Unable to connect to server. " + error);
                        }
                    }
            );

        } catch (Exception e) {
            showEmpty("Something went wrong: " + e.getMessage());
        }
    }

    private void addPassCard(JSONObject pass) {

        String visitId = pass.optString("visit_id", "");
        String token = pass.optString("qr_token", "");
        String organization = pass.optString(
                "organization_name", "Not available");
        String host = pass.optString(
                "host_name", "Not available");
        String purpose = pass.optString(
                "visit_purpose", "Not available");
        String date = pass.optString(
                "visit_date", "Not available");
        String time = pass.optString(
                "visit_time", "Not available");
        String checkIn = pass.optString("check_in_at", "");

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(18), dp(20), dp(18), dp(20));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        background.setStroke(dp(1), Color.rgb(225, 232, 242));
        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(18);
        llPasses.addView(card, cardParams);

        TextView heading = new TextView(this);
        heading.setText("VISIT PASS #" + visitId);
        heading.setTextColor(Color.rgb(18, 52, 106));
        heading.setTextSize(19);
        heading.setGravity(Gravity.CENTER);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(heading);

        TextView status = new TextView(this);
        status.setText(checkIn.isEmpty()
                ? "APPROVED"
                : "CURRENTLY INSIDE");
        status.setTextColor(Color.rgb(22, 128, 75));
        status.setTextSize(13);
        status.setTypeface(null, android.graphics.Typeface.BOLD);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(8), 0, dp(12));
        card.addView(status);

        addDetail(card, "Organization", organization);
        addDetail(card, "Host", host);
        addDetail(card, "Purpose", purpose);
        addDetail(card, "Visit Date", date);
        addDetail(card, "Visit Time", time);

        if (token.isEmpty()) {
            TextView error = new TextView(this);
            error.setText("QR code is not available for this pass.");
            error.setTextColor(Color.RED);
            error.setGravity(Gravity.CENTER);
            card.addView(error);
            return;
        }

        try {
            Bitmap qrBitmap = generateQrBitmap(token);

            ImageView qrImage = new ImageView(this);
            qrImage.setImageBitmap(qrBitmap);
            qrImage.setScaleType(ImageView.ScaleType.FIT_CENTER);

            LinearLayout.LayoutParams imageParams =
                    new LinearLayout.LayoutParams(
                            dp(220),
                            dp(220)
                    );

            imageParams.topMargin = dp(18);
            imageParams.gravity = Gravity.CENTER;

            card.addView(qrImage, imageParams);

            TextView instruction = new TextView(this);
            instruction.setText(
                    "Show this QR code to security at entry and exit."
            );
            instruction.setTextColor(Color.rgb(90, 100, 115));
            instruction.setTextSize(13);
            instruction.setGravity(Gravity.CENTER);
            instruction.setPadding(0, dp(12), 0, 0);

            card.addView(instruction);

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to generate QR code.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void addDetail(LinearLayout card,
                           String label,
                           String value) {

        TextView detail = new TextView(this);

        detail.setText(label + ": " + value);
        detail.setTextColor(Color.rgb(51, 65, 85));
        detail.setTextSize(14);
        detail.setPadding(0, dp(5), 0, dp(5));

        card.addView(detail);
    }

    private Bitmap generateQrBitmap(String value) throws Exception {

        int size = 600;

        BitMatrix matrix = new MultiFormatWriter().encode(
                value,
                BarcodeFormat.QR_CODE,
                size,
                size
        );

        int width = matrix.getWidth();
        int height = matrix.getHeight();

        int[] pixels = new int[width * height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                pixels[y * width + x] =
                        matrix.get(x, y) ? Color.BLACK : Color.WHITE;
            }
        }

        Bitmap bitmap = Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
        );

        bitmap.setPixels(
                pixels,
                0,
                width,
                0,
                0,
                width,
                height
        );

        return bitmap;
    }

    private void showEmpty(String message) {

        llPasses.removeAllViews();

        tvTotal.setText("Approved Passes: 0");
        tvEmpty.setText(message);
        tvEmpty.setVisibility(android.view.View.VISIBLE);
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }
}
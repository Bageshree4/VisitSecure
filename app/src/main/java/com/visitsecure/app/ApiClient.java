package com.visitsecure.app;
import android.view.View;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiClient {

    public interface ApiCallback {
        void onSuccess(JSONObject response);

        void onError(String error);
    }

    public static void postJson(
            String apiUrl,
            JSONObject requestData,
            ApiCallback callback) {

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(apiUrl);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                // Send JSON data to PHP
                try (OutputStream outputStream =
                             connection.getOutputStream()) {

                    outputStream.write(
                            requestData.toString().getBytes("UTF-8")
                    );
                }

                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 400) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                if (inputStream == null) {
                    throw new Exception(
                            "Server returned HTTP " + responseCode
                    );
                }

                StringBuilder responseText = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream, "UTF-8"))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        responseText.append(line);
                    }
                }



                android.util.Log.d(
                        "VISITSECURE_POST",
                        "URL: " + apiUrl
                );

                android.util.Log.d(
                        "VISITSECURE_POST",
                        "Request: " + requestData.toString()
                );

                android.util.Log.d(
                        "VISITSECURE_POST",
                        "HTTP Code: " + responseCode
                );

                android.util.Log.d(
                        "VISITSECURE_POST",
                        "Response: " + responseText.toString()
                );

                JSONObject jsonResponse =
                        new JSONObject(responseText.toString());
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onSuccess(jsonResponse)
                );

            } catch (Exception e) {

                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError(e.getMessage())
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    public static void getJson(
            String apiUrl,
            ApiCallback callback) {

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(apiUrl);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 400) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                if (inputStream == null) {
                    throw new Exception("HTTP Error: " + responseCode);
                }

                StringBuilder responseText = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream, "UTF-8"))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        responseText.append(line);
                    }
                }

                android.util.Log.d(
                        "VISITSECURE_API",
                        "URL: " + apiUrl
                );

                android.util.Log.d(
                        "VISITSECURE_API",
                        "Response: " + responseText
                );

                JSONObject jsonResponse =
                        new JSONObject(responseText.toString());

                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onSuccess(jsonResponse)
                );


            } catch (Exception e) {

                final String errorMessage =
                        (e.getMessage() == null)
                                ? "Unknown API error"
                                : e.getMessage();

                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError(errorMessage)
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }
}
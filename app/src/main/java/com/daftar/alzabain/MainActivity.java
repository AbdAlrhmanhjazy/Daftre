package com.daftar.alzabain;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.telephony.SmsManager;
import android.util.Base64;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private long backPressedTime = 0;

    private ValueCallback<Uri[]> filePathCallback;
    private ActivityResultLauncher<Intent> fileChooserLauncher;
    private ActivityResultLauncher<Intent> backupImportLauncher;

    private ActivityResultLauncher<String> contactsPermissionLauncher;
    private ActivityResultLauncher<Intent> contactPickerLauncher;

    private ActivityResultLauncher<String> micPermissionLauncher;
    private ActivityResultLauncher<Intent> voiceSpeechLauncher;
    private PermissionRequest pendingWebPermissionRequest;

    private ActivityResultLauncher<String> smsPermissionLauncher;
    private String pendingSmsJson = null;

    private static final String LOCAL_ASSET_URL = "file:///android_asset/index.html";
    private static final String REMOTE_HTML_URL = "https://abdalrhmanhjazy.github.io/Daftre/index.html";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(0xFF0B876B);
        }

        // 1. اختيار الصور (شعار المحل)
        fileChooserLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (filePathCallback == null) return;
                Uri[] results = null;
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) results = new Uri[]{uri};
                }
                filePathCallback.onReceiveValue(results);
                filePathCallback = null;
            }
        );

        // 2. استيراد ملف النسخة الاحتياطية (JSON)
        backupImportLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) readAndRestoreJson(uri);
                }
            }
        );

        // 3. نتيجة نافذة السماح لجهات الاتصال
        contactsPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchContactPicker();
                } else {
                    Toast.makeText(this, "يرجى السماح بالوصول لجهات الاتصال لاختيار الاسم والرقم", Toast.LENGTH_SHORT).show();
                }
            }
        );

        // 4. استقبال جهة الاتصال المختارة وإرسالها لصفحة HTML
        contactPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri contactUri = result.getData().getData();
                    if (contactUri != null) extractAndSendContact(contactUri);
                }
            }
        );

        // 5. نتيجة نافذة السماح للميكروفون
        micPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (pendingWebPermissionRequest != null) {
                    if (isGranted) {
                        pendingWebPermissionRequest.grant(pendingWebPermissionRequest.getResources());
                    } else {
                        pendingWebPermissionRequest.deny();
                    }
                    pendingWebPermissionRequest = null;
                    return;
                }
                if (isGranted) {
                    launchVoiceRecognizer();
                } else {
                    Toast.makeText(this, "يرجى السماح باستخدام الميكروفون للبحث الصوتي", Toast.LENGTH_SHORT).show();
                }
            }
        );

        // 6. استقبال نتيجة البحث الصوتي وإرسالها لصفحة HTML
        voiceSpeechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty()) {
                        String spokenText = JSONObject.quote(matches.get(0));
                        String js = "javascript:(function(){ var inp = document.getElementById('search-input'); if(inp){ inp.value = " + spokenText + "; renderPeopleList(); showToast('🔍 بحث عن: ' + " + spokenText + "); } })()";
                        webView.evaluateJavascript(js, null);
                    }
                }
            }
        );

        // 7. نتيجة نافذة السماح لإرسال الرسائل النصية (SMS)
        smsPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    if (pendingSmsJson != null) {
                        String dataToSend = pendingSmsJson;
                        pendingSmsJson = null;
                        executeDirectSmsBatch(dataToSend);
                    }
                } else {
                    pendingSmsJson = null;
                    Toast.makeText(this, "⚠️ يرجى تفعيل إذن الرسائل (SMS) من إعدادات التطبيق لإرسال التذكيرات", Toast.LENGTH_LONG).show();
                }
            }
        );

        // طلب إذن إرسال الرسائل فور فتح التطبيق إذا لم يكن ممنوحاً بعد
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
        }

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidApp");

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (MainActivity.this.filePathCallback != null) {
                    MainActivity.this.filePathCallback.onReceiveValue(null);
                }
                MainActivity.this.filePathCallback = filePathCallback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                try {
                    fileChooserLauncher.launch(Intent.createChooser(intent, "اختر صورة"));
                } catch (Exception e) {
                    MainActivity.this.filePathCallback = null;
                    return false;
                }
                return true;
            }

            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> {
                    if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        request.grant(request.getResources());
                    } else {
                        pendingWebPermissionRequest = request;
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
                    }
                });
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.startsWith("https://wa.me/") || url.startsWith("sms:") || url.startsWith("tel:") || url.startsWith("https://t.me/") || url.startsWith("https://drive.google.com/")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "التطبيق المطلوب غير مثبت", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            }
        });

        loadSmartOfflineOrUpdatedHtml(false);
        setContentView(webView);
    }

    private void loadSmartOfflineOrUpdatedHtml(boolean forceNotify) {
        File localUpdatedFile = new File(getFilesDir(), "cached_index.html");

        if (localUpdatedFile.exists() && localUpdatedFile.length() > 2000) {
            webView.loadUrl("file://" + localUpdatedFile.getAbsolutePath());
        } else {
            webView.loadUrl(LOCAL_ASSET_URL);
        }

        new Thread(() -> {
            try {
                URL url = new URL(REMOTE_HTML_URL + "?t=" + System.currentTimeMillis());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(9000);
                conn.setReadTimeout(9000);
                conn.setRequestProperty("Cache-Control", "no-cache");

                if (conn.getResponseCode() == 200) {
                    InputStream in = conn.getInputStream();
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int len;
                    while ((len = in.read(buf)) != -1) {
                        out.write(buf, 0, len);
                    }
                    String newHtml = out.toString("UTF-8");
                    in.close();

                    if (newHtml.contains("</html>") && newHtml.contains("APP_CURRENT_VERSION")) {
                        String oldHtml = "";
                        if (localUpdatedFile.exists()) {
                            oldHtml = readFileAsString(localUpdatedFile);
                        }

                        if (!newHtml.equals(oldHtml)) {
                            FileOutputStream fos = new FileOutputStream(localUpdatedFile);
                            fos.write(newHtml.getBytes("UTF-8"));
                            fos.close();

                            runOnUiThread(() -> {
                                webView.loadUrl("file://" + localUpdatedFile.getAbsolutePath());
                                Toast.makeText(MainActivity.this, "✨ تم تحديث التطبيق إلى أحدث إصدار تلقائياً", Toast.LENGTH_SHORT).show();
                            });
                        } else if (forceNotify) {
                            runOnUiThread(() -> {
                                webView.loadUrl("file://" + localUpdatedFile.getAbsolutePath());
                                Toast.makeText(MainActivity.this, "✅ التطبيق محدّث بالفعل على آخر إصدار", Toast.LENGTH_SHORT).show();
                            });
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    private String readFileAsString(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = fis.read(buf)) != -1) {
                bos.write(buf, 0, len);
            }
            return bos.toString("UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    private void executeDirectSmsBatch(String jsonList) {
        new Thread(() -> {
            try {
                JSONArray arr = new JSONArray(jsonList);
                SmsManager smsManager;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    smsManager = getSystemService(SmsManager.class);
                } else {
                    smsManager = SmsManager.getDefault();
                }

                if (smsManager == null) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "⚠️ تعذر الوصول إلى شريحة الاتصال", Toast.LENGTH_LONG).show());
                    return;
                }

                int sentCount = 0;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    String phone = obj.optString("phone", "").trim();
                    String msg = obj.optString("msg", "");
                    if (!phone.isEmpty() && !msg.isEmpty()) {
                        ArrayList<String> parts = smsManager.divideMessage(msg);
                        smsManager.sendMultipartTextMessage(phone, null, parts, null, null);
                        sentCount++;
                        Thread.sleep(400);
                    }
                }

                final int finalSent = sentCount;
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "✅ تم إرسال " + finalSent + " رسالة SMS فردية بنجاح!", Toast.LENGTH_LONG).show();
                    String js = "javascript:(function(){ if(typeof showToast === 'function') showToast('✅ تم إرسال " + finalSent + " رسالة SMS فردية بنجاح!'); })()";
                    webView.evaluateJavascript(js, null);
                });
            } catch (SecurityException se) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "⚠️ فعّل إذن الرسائل من إعدادات التطبيق في الهاتف", Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "⚠️ تعذر الإرسال: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void launchContactPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
            contactPickerLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح جهات الاتصال", Toast.LENGTH_SHORT).show();
        }
    }

    private void extractAndSendContact(Uri contactUri) {
        try (Cursor cursor = getContentResolver().query(
                contactUri,
                new String[]{
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                },
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                String phone = cursor.getString(1);
                if (phone != null) phone = phone.replaceAll("\\s+", "");
                String safeName = JSONObject.quote(name != null ? name : "");
                String safePhone = JSONObject.quote(phone != null ? phone : "");
                String js = "javascript:(function(){ " +
                    "var n = document.getElementById('person-name-input'); " +
                    "var p = document.getElementById('person-phone-input'); " +
                    "if(n) n.value = " + safeName + "; " +
                    "if(p) p.value = " + safePhone + "; " +
                    "if(typeof showToast === 'function') showToast('تم جلب الاسم والرقم ✓'); " +
                    "})()";
                webView.evaluateJavascript(js, null);
            }
        } catch (Exception e) {
            Toast.makeText(this, "تعذر قراءة بيانات جهة الاتصال", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchVoiceRecognizer() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث الآن باسم الزبون...");
            voiceSpeechLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "البحث الصوتي غير متوفر على هذا الجهاز", Toast.LENGTH_SHORT).show();
        }
    }

    private void readAndRestoreJson(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            if (is != null) is.close();

            String safeJson = JSONObject.quote(sb.toString());
            String js = "javascript:(function(){ try { var p = JSON.parse(" + safeJson + "); if(p.people && p.transactions){ db = p; saveDB(); showToast('تمت استعادة النسخة بنجاح! 🎉'); } else { showToast('⚠️ ملف غير صالح'); } } catch(e){ showToast('⚠️ خطأ في قراءة الملف'); } })()";
            webView.evaluateJavascript(js, null);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر قراءة الملف المختار", Toast.LENGTH_SHORT).show();
        }
    }

    private Uri saveToDownloadsAndGetUri(byte[] data, String fileName, String mimeType) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream os = getContentResolver().openOutputStream(uri);
                    if (os != null) {
                        os.write(data);
                        os.close();
                        return uri;
                    }
                }
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadsDir.exists()) downloadsDir.mkdirs();
                File file = new File(downloadsDir, fileName);
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(data);
                fos.close();
                return Uri.fromFile(file);
            }
        } catch (Exception e) {}
        return null;
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void sendBulkDirectSMS(String jsonList) {
            runOnUiThread(() -> {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                    executeDirectSmsBatch(jsonList);
                } else {
                    pendingSmsJson = jsonList;
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
                }
            });
        }

        @JavascriptInterface
        public void openContactsWithPermission() {
            runOnUiThread(() -> {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                    launchContactPicker();
                } else {
                    contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
                }
            });
        }

        @JavascriptInterface
        public void startVoiceSearchWithPermission() {
            runOnUiThread(() -> {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    launchVoiceRecognizer();
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
                }
            });
        }

        @JavascriptInterface
        public void saveFile(String base64Data, String fileName) {
            runOnUiThread(() -> {
                try {
                    String cleanBase64 = base64Data.contains(",") ? base64Data.split(",")[1] : base64Data;
                    byte[] data = Base64.decode(cleanBase64, Base64.DEFAULT);
                    String mime = fileName.endsWith(".png") ? "image/png" : (fileName.endsWith(".pdf") ? "application/pdf" : "application/json");
                    Uri savedUri = saveToDownloadsAndGetUri(data, fileName, mime);
                    if (savedUri != null) {
                        Toast.makeText(MainActivity.this, "تم الحفظ في التنزيلات: " + fileName, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(MainActivity.this, "تعذر حفظ الملف", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "حدث خطأ أثناء الحفظ", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void shareBackupFile(String base64Data, String fileName) {
            runOnUiThread(() -> {
                try {
                    String cleanBase64 = base64Data.contains(",") ? base64Data.split(",")[1] : base64Data;
                    byte[] data = Base64.decode(cleanBase64, Base64.DEFAULT);
                    String mime = fileName.endsWith(".pdf") ? "application/pdf" : "application/json";

                    Uri fileUri = saveToDownloadsAndGetUri(data, fileName, mime);
                    if (fileUri == null) {
                        Toast.makeText(MainActivity.this, "تعذر تجهيز الملف للمشاركة", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Intent chooser = new Intent(Intent.ACTION_SEND);
                    chooser.setType(mime);
                    chooser.putExtra(Intent.EXTRA_STREAM, fileUri);
                    chooser.putExtra(Intent.EXTRA_SUBJECT, fileName);
                    chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(chooser, "مشاركة الملف عبر..."));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "حدث خطأ أثناء مشاركة الملف", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void openBackupPicker() {
            runOnUiThread(() -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    backupImportLauncher.launch(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "تعذر فتح مدير الملفات", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void printPage() {
            runOnUiThread(() -> {
                try {
                    PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                    PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter("Doyouni_Statement");
                    if (printManager != null) {
                        printManager.print("كشف_حساب_ديوني", printAdapter, new PrintAttributes.Builder().build());
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "تعذر فتح شاشة الطباعة", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void forceReloadLatest(String version) {
            runOnUiThread(() -> {
                webView.clearCache(true);
                loadSmartOfflineOrUpdatedHtml(true);
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            if (backPressedTime + 2000 > System.currentTimeMillis()) {
                super.onBackPressed();
            } else {
                Toast.makeText(this, "اضغط مرة أخرى للخروج من ديوني", Toast.LENGTH_SHORT).show();
                backPressedTime = System.currentTimeMillis();
            }
        }
    }
}

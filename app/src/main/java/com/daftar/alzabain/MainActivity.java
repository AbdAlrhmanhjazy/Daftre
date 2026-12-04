package com.daftar.alzabain;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private long backPressedTime = 0;
    private ValueCallback<Uri[]> filePathCallback;
    private ActivityResultLauncher<Intent> fileChooserLauncher;
    private ActivityResultLauncher<Intent> backupImportLauncher;

    private static final String APP_URL = "https://abdalrhmanhjazy.github.io/Daftre/";
    private static final String FALLBACK_ASSET_URL = "file:///android_asset/index.html";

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

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);

        if (isNetworkAvailable()) {
            settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        } else {
            settings.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        }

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
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.startsWith("https://wa.me/") || url.startsWith("sms:") || url.startsWith("tel:")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "التطبيق المطلوب غير مثبت", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                if (failingUrl != null && failingUrl.equals(APP_URL)) {
                    view.loadUrl(FALLBACK_ASSET_URL);
                }
            }
        });

        webView.loadUrl(APP_URL);
        setContentView(webView);
    }

    private boolean isNetworkAvailable() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
                return activeNetwork != null && activeNetwork.isConnected();
            }
        } catch (Exception e) {}
        return false;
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
        public void saveFile(String base64Data, String fileName) {
            runOnUiThread(() -> {
                try {
                    String cleanBase64 = base64Data.contains(",") ? base64Data.split(",")[1] : base64Data;
                    byte[] data = Base64.decode(cleanBase64, Base64.DEFAULT);
                    String mime = fileName.endsWith(".png") ? "image/png" : "application/json";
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

                    // حفظ الملف عبر MediaStore والحصول على رابط Uri الرسمي القابل للمشاركة مباشرة
                    Uri fileUri = saveToDownloadsAndGetUri(data, fileName, "application/json");
                    if (fileUri == null) {
                        Toast.makeText(MainActivity.this, "تعذر تجهيز ملف النسخة الاحتياطية", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // محاولة فتح تطبيق Google Drive مباشرة أولاً
                    Intent driveIntent = new Intent(Intent.ACTION_SEND);
                    driveIntent.setType("application/json");
                    driveIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
                    driveIntent.putExtra(Intent.EXTRA_SUBJECT, fileName);
                    driveIntent.setPackage("com.google.android.apps.docs");
                    driveIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                    try {
                        startActivity(driveIntent);
                    } catch (Exception ex) {
                        // إذا لم يكن تطبيق Drive مثبتاً، افتح قائمة المشاركة العامة
                        Intent chooser = new Intent(Intent.ACTION_SEND);
                        chooser.setType("application/json");
                        chooser.putExtra(Intent.EXTRA_STREAM, fileUri);
                        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(Intent.createChooser(chooser, "احفظ النسخة في Google Drive"));
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "حدث خطأ أثناء مشاركة النسخة", Toast.LENGTH_SHORT).show();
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
                    PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter("Daftari_Statement");
                    if (printManager != null) {
                        printManager.print("كشف_حساب_دفتري", printAdapter, new PrintAttributes.Builder().build());
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "تعذر فتح شاشة الطباعة", Toast.LENGTH_SHORT).show();
                }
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
                Toast.makeText(this, "اضغط مرة أخرى للخروج من دفتري", Toast.LENGTH_SHORT).show();
                backPressedTime = System.currentTimeMillis();
            }
        }
    }
}

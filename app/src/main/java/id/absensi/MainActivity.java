package id.absensi;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.webkit.*;

public class MainActivity extends Activity {
  // GANTI dengan link deploy Apps Script Anda (berakhiran /exec)
  private static final String URL = "https://script.google.com/macros/s/AKfycbySYkp_YJLhkFQSWxnwYWcpKGBA6WxUKm-Dn9W944LN4ADyFFBQ01TUa8ufGNSKa-h_/exec";
  private ValueCallback<Uri[]> callback;
  private Uri foto;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    WebView web = new WebView(this);
    setContentView(web);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
    web.setWebViewClient(new WebViewClient());
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (callback != null) callback.onReceiveValue(null);
        callback = cb;
        if (foto != null) getContentResolver().delete(foto, null, null);
        foto = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new android.content.ContentValues());
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, foto);
        i.putExtra("android.intent.extras.CAMERA_FACING", 1);
        i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        startActivityForResult(i, 1);
        return true;
      }
    });
    web.loadUrl(URL);
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (callback == null) return;
    callback.onReceiveValue(res == RESULT_OK ? new Uri[]{foto} : null);
    callback = null;
  }
}

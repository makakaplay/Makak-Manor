package play.makaka.manor;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import org.json.JSONObject;

/** Offline WebView wrapper; only bundled assets are accessible. No INTERNET permission. */
public class MainActivity extends Activity {
    private static final String HOST="appassets.androidplatform.net";
    private static final String HOME="https://"+HOST+"/index.html";
    private WebView web;
    private ValueCallback<Uri[]> chooser;
    private byte[] pendingExport;
    private static final int PICK=20, EXPORT=21;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web=new WebView(this); setContentView(web);
        WebSettings settings=web.getSettings(); settings.setJavaScriptEnabled(true); settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false); settings.setAllowContentAccess(true); settings.setSupportZoom(false);
        settings.setMediaPlaybackRequiresUserGesture(true); settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setJavaScriptCanOpenWindowsAutomatically(false); WebView.setWebContentsDebuggingEnabled(false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r){return !HOME.equals(r.getUrl().toString());}
            @Override public WebResourceResponse shouldInterceptRequest(WebView w, WebResourceRequest r){
                Uri u=r.getUrl(); String path=u.getPath();
                if(!"https".equals(u.getScheme())||!HOST.equals(u.getHost())||!"GET".equals(r.getMethod()))return denied();
                if(path==null||path.equals("/"))path="/index.html";
                String mime;switch(path){case "/index.html":mime="text/html";break;case "/manifest.webmanifest":mime="application/manifest+json";break;case "/assets/icon.svg":mime="image/svg+xml";break;case "/assets/icon-192.png":case "/assets/icon-512.png":mime="image/png";break;default:mime=null;}if(mime==null)return denied();
                try{return new WebResourceResponse(mime,mime.startsWith("image/")?null:"UTF-8",getAssets().open(path.substring(1)));}catch(IOException e){return denied();}
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params){
                if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;
                Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);
                try{startActivityForResult(i,PICK);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;}
                return true;
            }
        });
        web.addJavascriptInterface(new BackupBridge(),"AndroidManor");
        immersive(); web.loadUrl(HOME);
    }
    private WebResourceResponse denied(){return new WebResourceResponse("text/plain","UTF-8",403,"Blocked",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
    private void immersive(){getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)immersive();}
    public final class BackupBridge {
        @JavascriptInterface public void exportBackup(String payload){
            if(payload==null||payload.length()>2*1024*1024)return;
            final byte[] bytes=payload.getBytes(StandardCharsets.UTF_8);if(bytes.length>2*1024*1024)return;
            try{if(!"MAKAK_MANOR_SAVE".equals(new JSONObject(payload).optString("format")))return;}catch(Exception e){return;}
            runOnUiThread(()->{if(pendingExport!=null)return;pendingExport=bytes;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"MAKAK_MANOR_save.json");try{startActivityForResult(i,EXPORT);}catch(Exception e){pendingExport=null;Toast.makeText(MainActivity.this,"Не удалось открыть сохранение",Toast.LENGTH_SHORT).show();}});
        }
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==PICK&&chooser!=null){chooser.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);chooser=null;}
        if(request==EXPORT){byte[] bytes=pendingExport;pendingExport=null;if(result!=RESULT_OK||data==null||data.getData()==null||bytes==null)return;
            try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new IOException();out.write(bytes);Toast.makeText(this,"Сохранение экспортировано",Toast.LENGTH_SHORT).show();}catch(IOException e){Toast.makeText(this,"Не удалось записать файл",Toast.LENGTH_LONG).show();}}
    }
    @Override public void onBackPressed(){web.evaluateJavascript("document.getElementById('modeMansion')?.getClientRects().length ? (document.getElementById('modeMansion').click(),true):false",x->{if(!"true".equals(x))super.onBackPressed();});}
    @Override protected void onPause(){super.onPause();web.onPause();}
    @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
    @Override protected void onDestroy(){if(web!=null)web.destroy();super.onDestroy();}
}

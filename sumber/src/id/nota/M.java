package id.nota;
import android.app.*;import android.os.*;import android.content.*;import android.net.Uri;import android.webkit.*;import android.widget.*;import android.print.*;
public class M extends Activity{
 WebView w;String base;ValueCallback<Uri[]> cb;
 public void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);
  w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);
  w.addJavascriptInterface(this,"Android");
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();
    if(u.startsWith(base+"/"))return false;
    try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){toast("Aplikasi tidak ditemukan");}return true;}
   public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())minta();}});
  w.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){
    if(cb!=null)cb.onReceiveValue(null);cb=c;
    try{startActivityForResult(p.createIntent(),1);}catch(Exception e){cb=null;return false;}return true;}});
  base=getPreferences(0).getString("url","");
  if(base.length()==0)minta();else w.loadUrl(base+"/");}
 void toast(String s){Toast.makeText(this,s,1).show();}
 void minta(){final EditText t=new EditText(this);t.setText(base);t.setHint("nota.nama.workers.dev");
  new AlertDialog.Builder(this).setTitle("Alamat web nota").setView(t).setCancelable(true)
  .setPositiveButton("Buka",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int i){
   String u=t.getText().toString().trim().replaceFirst("^https?://","").replaceFirst("/+$","");
   if(u.length()==0){minta();return;}base="https://"+u;getPreferences(0).edit().putString("url",base).apply();w.loadUrl(base+"/");}}).show();}
 protected void onActivityResult(int q,int res,Intent d){if(q==1&&cb!=null){cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res,d));cb=null;}}
 public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
 @JavascriptInterface public void cetak(){runOnUiThread(new Runnable(){public void run(){
  ((PrintManager)getSystemService(PRINT_SERVICE)).print("Nota",w.createPrintDocumentAdapter("Nota"),new PrintAttributes.Builder().build());}});}
 @JavascriptInterface public void ganti(){runOnUiThread(new Runnable(){public void run(){minta();}});}
}

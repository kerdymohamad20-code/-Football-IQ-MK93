package com.footballiq.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import androidx.webkit.WebViewAssetLoader;
import com.google.android.gms.ads.*;
import com.google.android.gms.ads.interstitial.*;
import com.google.android.gms.ads.rewarded.*;
public class MainActivity extends Activity {
 private WebView web;
 private RewardedAd rewarded;
 private InterstitialAd interstitial;
 private boolean rewardLoading, interLoading;
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  web=new WebView(this);setContentView(web);
  web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);
  web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);
  WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !"appassets.androidplatform.net".equals(r.getUrl().getHost());}
  });
  web.addJavascriptInterface(new AdsBridge(),"NativeAds");web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
  // Google demo units only. No monetization or personalized advertising in this prototype.
  MobileAds.setRequestConfiguration(new RequestConfiguration.Builder().setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE).setTagForUnderAgeOfConsent(RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE).setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G).build());
  MobileAds.initialize(this,s->runOnUiThread(this::preload));
 }
 private void preload(){
  if(rewarded==null&&!rewardLoading){rewardLoading=true;RewardedAd.load(this,"ca-app-pub-3940256099942544/5224354917",new AdRequest.Builder().build(),new RewardedAdLoadCallback(){@Override public void onAdLoaded(RewardedAd a){rewardLoading=false;rewarded=a;}@Override public void onAdFailedToLoad(LoadAdError e){rewardLoading=false;}});}
  if(interstitial==null&&!interLoading){interLoading=true;InterstitialAd.load(this,"ca-app-pub-3940256099942544/1033173712",new AdRequest.Builder().build(),new InterstitialAdLoadCallback(){@Override public void onAdLoaded(InterstitialAd a){interLoading=false;interstitial=a;}@Override public void onAdFailedToLoad(LoadAdError e){interLoading=false;}});}
 }
 private void done(boolean earned){if(web!=null)web.evaluateJavascript("window.adResult("+earned+")",null);preload();}
 private class AdsBridge {@JavascriptInterface public void show(String kind){runOnUiThread(()->{
  if("rewarded".equals(kind)&&rewarded!=null){RewardedAd a=rewarded;rewarded=null;final boolean[] earned={false};a.setFullScreenContentCallback(new FullScreenContentCallback(){@Override public void onAdDismissedFullScreenContent(){done(earned[0]);}@Override public void onAdFailedToShowFullScreenContent(AdError e){done(false);}});a.show(MainActivity.this,r->earned[0]=true);}
  else if("interstitial".equals(kind)&&interstitial!=null){InterstitialAd a=interstitial;interstitial=null;a.setFullScreenContentCallback(new FullScreenContentCallback(){@Override public void onAdDismissedFullScreenContent(){done(true);}@Override public void onAdFailedToShowFullScreenContent(AdError e){done(false);}});a.show(MainActivity.this);}
  else done(false);
 });}}
 @Override protected void onDestroy(){if(web!=null){web.removeJavascriptInterface("NativeAds");web.destroy();web=null;}super.onDestroy();}
}

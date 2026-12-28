package com.nexus.ai;
import android.app.Activity; import android.content.Context; import android.content.Intent; import android.media.projection.MediaProjectionManager; import android.os.Build; import android.os.Bundle; import android.view.Gravity; import android.widget.Button; import android.widget.EditText; import android.widget.LinearLayout; import android.widget.TextView;
public class MainActivity extends Activity {
 private static final int REQUEST_CAPTURE=4101; private TextView status; private EditText endpoint,token;
 private TextView label(String s,int z,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);return t;}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xFF050505);getWindow().setNavigationBarColor(0xFF050505);ui();}
 private void ui(){
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(28,42,28,24);root.setBackgroundColor(0xFF050505);
 TextView brand=label("NEXUS AI",30,0xFFFFFFFF);brand.setGravity(Gravity.CENTER);root.addView(brand);
 TextView sub=label("ROBLOX COMPANION • SCREEN RELAY",11,0xFF888888);sub.setGravity(Gravity.CENTER);sub.setPadding(0,6,0,22);root.addView(sub);
 root.addView(label("YOUR RELAY SERVER URL",12,0xFFAAAAAA));endpoint=new EditText(this);endpoint.setSingleLine(true);endpoint.setTextColor(-1);endpoint.setHintTextColor(0xFF777777);endpoint.setHint("https://your-server.example/frame");endpoint.setText(getSharedPreferences("nexus_ai", MODE_PRIVATE).getString("endpoint",""));root.addView(endpoint);
 root.addView(label("ACCESS TOKEN (OPTIONAL)",12,0xFFAAAAAA));token=new EditText(this);token.setSingleLine(true);token.setTextColor(-1);token.setHintTextColor(0xFF777777);token.setHint("Token");token.setInputType(0x00000081);token.setText(getSharedPreferences("nexus_ai", MODE_PRIVATE).getString("token",""));root.addView(token);
 Button save=new Button(this);save.setText("SAVE SERVER SETTINGS");save.setOnClickListener(v->save());root.addView(save);
 status=label("Screen sharing is off. No frames are sent until a server URL is set.",14,0xFFCCCCCC);status.setGravity(Gravity.CENTER);status.setPadding(0,18,0,18);root.addView(status);
 Button start=new Button(this);start.setText("START SCREEN CAPTURE");start.setOnClickListener(v->{save();requestCapture();});root.addView(start);
 Button stop=new Button(this);stop.setText("STOP CAPTURE + RELAY");stop.setOnClickListener(v->{Intent i=new Intent(this,ScreenCaptureService.class);i.setAction(ScreenCaptureService.ACTION_STOP);startService(i);status.setText("Capture and relay stopped.");});root.addView(stop);
 TextView note=label("Frames are reduced to 640 px wide and sent about once every 2 seconds to the exact URL entered. Use a server you control and HTTPS outside your private network. Android asks permission before capture. No game injection or hidden client access.",12,0xFF777777);note.setPadding(2,22,2,0);root.addView(note);setContentView(root);
 }
 private void save(){getSharedPreferences("nexus_ai", MODE_PRIVATE).edit().putString("endpoint",endpoint.getText().toString().trim()).putString("token",token.getText().toString().trim()).apply();status.setText("Settings saved. Relay is active only during screen capture.");}
 private void requestCapture(){MediaProjectionManager m=(MediaProjectionManager)getSystemService(Context.MEDIA_PROJECTION_SERVICE);startActivityForResult(m.createScreenCaptureIntent(),REQUEST_CAPTURE);}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==REQUEST_CAPTURE&&c==RESULT_OK&&d!=null){Intent s=new Intent(this,ScreenCaptureService.class);s.putExtra(ScreenCaptureService.EXTRA_RESULT_CODE,c);s.putExtra(ScreenCaptureService.EXTRA_DATA,d);if(Build.VERSION.SDK_INT>=26)startForegroundService(s);else startService(s);status.setText("Capture active. Frames relay only if a server URL is configured.");}else if(r==REQUEST_CAPTURE)status.setText("Permission was not granted.");}
}
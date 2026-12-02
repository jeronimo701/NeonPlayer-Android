package neon.androidplayer;

/** Test APK process does not inherit the target APK's Kotlin runtime. SDK-only fixture. */
public class FakeTorrServeActivity extends android.app.Activity {
    private volatile java.net.ServerSocket server;
    @Override public void onCreate(android.os.Bundle state) {
        super.onCreate(state);
        android.widget.TextView text=new android.widget.TextView(this);
        text.setText("QA external server starting");setContentView(text);
        new Thread(() -> {
            try {
                Thread.sleep(700);
                java.net.ServerSocket listener=new java.net.ServerSocket(getIntent().getIntExtra("port",18990));
                server=listener;
                while(!listener.isClosed())try(java.net.Socket client=listener.accept()) {
                    java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream()));
                    String line;while((line=in.readLine())!=null&&!line.isEmpty()){}
                    byte[] body="MatriX.QA".getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    client.getOutputStream().write(("HTTP/1.1 200 OK\r\nContent-Length: "+body.length+"\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    client.getOutputStream().write(body);
                }
            }catch(Exception ignored){}
        },"QA external server").start();
    }
    @Override public void onStop(){try{if(server!=null)server.close();}catch(Exception ignored){}super.onStop();finish();}
}

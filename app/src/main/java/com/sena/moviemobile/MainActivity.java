package com.sena.moviemobile;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** MOVIE Mobile: interfaz nativa que consume la API REST PHP/MySQL existente. */
public final class MainActivity extends Activity {
    private final ExecutorService network = Executors.newSingleThreadExecutor();
    private ApiClient api;
    private LinearLayout root;
    private EditText url, name, email, password, movieId;
    private TextView status, output;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        api = new ApiClient("http://10.0.2.2:8000"); // Emulador Android -> PC anfitrión.
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(18 * getResources().getDisplayMetrics().density);
        root.setPadding(pad,pad,pad,pad);
        scroll.addView(root);
        setContentView(scroll);
        label("MOVIE Mobile", 26);
        label("SENA · GA8-AA2-EV02 · Android Java + API PHP + MySQL", 14);
        url = field("URL de la API (emulador: http://10.0.2.2:8000)", "http://10.0.2.2:8000", false);
        button("Guardar URL", () -> {
            try { api.setBaseUrl(url.getText().toString()); setStatus("Servidor: " + api.getBaseUrl()); }
            catch(Exception e) { setStatus(e.getMessage()); }
        });
        button("Probar conexión", () -> call("GET","/api/health",null, r -> show(r)));
        label("Cuenta",20);
        name = field("Nombre (registro)", "",false);
        email = field("Correo", "", false);
        password = field("Contraseña", "",true);
        button("Registrarse", () -> {
            String n=name.getText().toString().trim();
            String e=email.getText().toString().trim();
            String p=password.getText().toString();
            if(n.length()<2 || !Validation.validEmail(e) || !Validation.validPassword(p)) {
                setStatus("Usa nombre de 2+ caracteres, correo válido y contraseña de 8 a 72 caracteres"); return;
            }
            try { JSONObject body = new JSONObject().put("name",n).put("email",e).put("password",p);
                call("POST","/api/auth/register",body,this::show);
            } catch(Exception ex) {setStatus("Error al preparar registro");}
        });
        button("Iniciar sesión", () -> {
            if(!Validation.validEmail(email.getText().toString())) {setStatus("Correo inválido");return;}
            try { JSONObject b=new JSONObject().put("email",email.getText().toString().trim())
                    .put("password",password.getText().toString());
                call("POST","/api/auth/login",b, r -> {
                    api.setToken(r.optString("token"));
                    JSONObject user=r.optJSONObject("user");
                    String role=user==null?"":user.optString("role");
                    showText("Sesión iniciada. Rol: " + role);
                    password.setText("");
                });
            } catch(Exception ex) {setStatus("Error al preparar inicio de sesión");}
        });
        button("Cerrar sesión", () -> { api.logout(); setStatus("Sesión finalizada"); showText(""); });
        label("Películas y favoritos",20);
        button("Ver catálogo", () -> call("GET","/api/movies",null, r -> list(r.optJSONArray("data"))));
        button("Ver mis favoritos", () -> authCall("GET","/api/favorites",null, r -> list(r.optJSONArray("data"))));
        movieId = field("ID de película", "1",false);
        button("Agregar a favoritos", () -> {
            int id = selectedMovieId(); if(id<1)return;
            try{ authCall("POST","/api/favorites",new JSONObject().put("movie_id",id),this::show); }
            catch(Exception ex){setStatus("Error al preparar favorito");}
        });
        button("Quitar de favoritos", () -> {
            int id=selectedMovieId();if(id<1)return;
            authCall("DELETE","/api/favorites/"+id,null,this::show);
        });
        button("Mi perfil", () -> authCall("GET","/api/users/me",null,this::show));
        status=label("Listo. Inicia el servidor PHP y prueba la conexión.",14);
        output=label("",15);
    }
    private int selectedMovieId() {
        try{int id=Integer.parseInt(movieId.getText().toString().trim());
            if(Validation.validMovieId(id))return id;
        }catch(Exception ignored){} setStatus("Introduce un ID de película mayor que cero");return -1;
    }
    private EditText field(String hint,String value,boolean secret) {
        EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setText(value);
        if(secret)e.setInputType(129);root.addView(e);return e;
    }
    private TextView label(String s,int size) {
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(0,10,0,10);
        root.addView(t);return t;
    }
    private void button(String s,Runnable action) {
        Button b=new Button(this);b.setText(s);root.addView(b);b.setOnClickListener(v->action.run());
    }
    private void setStatus(String s) {if(status!=null)status.setText(s);}
    private void showText(String s) {if(output!=null)output.setText(s);}
    private void show(JSONObject r) {showText(r.toString());}
    private void list(JSONArray items) {
        if(items==null){showText("No se recibieron datos");return;}
        if(items.length()==0){showText("Sin resultados");return;}
        StringBuilder b=new StringBuilder();
        for(int i=0;i<items.length();i++) {
            JSONObject m=items.optJSONObject(i);if(m==null)continue;
            b.append("#").append(m.optInt("id")).append(" · ").append(m.optString("title"))
              .append(" (").append(m.optInt("release_year")).append(")\n")
              .append(m.optString("director")).append(" · ").append(m.optString("genre"))
              .append("\n\n");
        } showText(b.toString());
    }
    private interface Result {void handle(JSONObject response) throws Exception;}
    private void authCall(String method,String path,JSONObject body,Result result) {
        if(!api.authenticated()){setStatus("Primero inicia sesión");return;}
        call(method,path,body,result);
    }
    private void call(String method,String path,JSONObject body,Result result) {
        setStatus("Procesando solicitud...");
        network.execute(()->{
            try {JSONObject r=api.request(method,path,body);
                runOnUiThread(()->{try{setStatus("Operación exitosa");result.handle(r);}catch(Exception e){setStatus("Error al mostrar resultado");}});
            } catch(Exception e){runOnUiThread(()->setStatus("Error: "+e.getMessage()));}
        });
    }
    @Override protected void onDestroy(){network.shutdownNow();super.onDestroy();}
}

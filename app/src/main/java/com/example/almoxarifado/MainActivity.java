package com.example.almoxarifado;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** Restaura a sessão e encaminha o usuário para a tela correspondente ao perfil. */
public class MainActivity extends AppCompatActivity {
    private boolean encaminhado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AppData.RepositoryProvider.AUTH.restaurarSessao(new AppData.Callback<AppData.Usuario>() {
            @Override
            public void ok(AppData.Usuario usuario) {
                if (usuario == null) {
                    abrir(LoginActivity.class, null);
                } else if (usuario.perfil == AppData.Perfil.ALMOXARIFE) {
                    abrir(HomeAlmoxarifeActivity.class, null);
                } else {
                    abrir(HomeSolicitanteActivity.class, null);
                }
            }

            @Override
            public void erro(String mensagem) {
                abrir(LoginActivity.class, mensagem);
            }
        });
    }

    private void abrir(Class<?> destino, String mensagem) {
        if (encaminhado || isFinishing()) return;
        encaminhado = true;
        if (mensagem != null && !mensagem.isEmpty())
            Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(this, destino);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

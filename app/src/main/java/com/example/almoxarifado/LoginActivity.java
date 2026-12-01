package com.example.almoxarifado;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AlmoxActivity {
    private TextInputLayout emailLayout, senhaLayout;
    private TextInputEditText email, senha;
    private MaterialButton entrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailLayout = findViewById(R.id.tilEmail);
        senhaLayout = findViewById(R.id.tilSenha);
        email = findViewById(R.id.etEmail);
        senha = findViewById(R.id.etSenha);
        entrar = findViewById(R.id.btnEntrar);

        entrar.setOnClickListener(v -> login());
        findViewById(R.id.btnCriarConta).setOnClickListener(v ->
                startActivity(new Intent(this, CadastroContaActivity.class)));
    }

    private void login() {
        emailLayout.setError(null);
        senhaLayout.setError(null);
        String emailTexto = texto(email);
        String senhaTexto = textoBruto(senha);

        if (emailTexto.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(emailTexto).matches()) {
            emailLayout.setError("Informe um e-mail válido.");
            return;
        }
        if (senhaTexto.length() < 6) {
            senhaLayout.setError("A senha deve ter pelo menos 6 caracteres.");
            return;
        }

        entrar.setEnabled(false);
        AppData.RepositoryProvider.AUTH.entrar(emailTexto, senhaTexto, new AppData.Callback<AppData.Usuario>() {
            @Override
            public void ok(AppData.Usuario usuario) {
                Class<?> tela = usuario.perfil == AppData.Perfil.ALMOXARIFE
                        ? HomeAlmoxarifeActivity.class : HomeSolicitanteActivity.class;
                Intent intent = new Intent(LoginActivity.this, tela);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void erro(String mensagem) {
                entrar.setEnabled(true);
                Snackbar.make(findViewById(android.R.id.content), mensagem, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private String texto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    private String textoBruto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString();
    }
}

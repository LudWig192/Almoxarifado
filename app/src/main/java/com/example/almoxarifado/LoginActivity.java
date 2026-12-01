package com.example.almoxarifado;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;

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
        if (savedInstanceState != null) {
            email.setText(savedInstanceState.getString("login_email", ""));
            senha.setText(savedInstanceState.getString("login_senha", ""));
        }
        email.addTextChangedListener(new SimpleWatcher(() -> emailLayout.setError(null)));
        senha.addTextChangedListener(new SimpleWatcher(() -> senhaLayout.setError(null)));
        entrar.setOnClickListener(v -> login());
        findViewById(R.id.btnCriarConta).setOnClickListener(v ->
                startActivity(new Intent(this, CadastroContaActivity.class)));
        email.setOnEditorActionListener((v, action, event) -> {
            senha.requestFocus();
            return true;
        });
        senha.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) login();
            return false;
        });
    }

    private void login() {
        emailLayout.setError(null);
        senhaLayout.setError(null);
        String emailTexto = email.getText() == null ? "" : email.getText().toString().trim();
        String senhaTexto = senha.getText() == null ? "" : senha.getText().toString();
        if (!Patterns.EMAIL_ADDRESS.matcher(emailTexto).matches()) {
            emailLayout.setError("Informe um e-mail válido.");
            return;
        }
        if (senhaTexto.length() < 6) {
            senhaLayout.setError("A senha deve ter pelo menos 6 caracteres.");
            return;
        }
        entrar.setEnabled(false);
        AppData.RepositoryProvider.AUTH.entrar(emailTexto, senhaTexto, new AppData.Callback<AppData.Usuario>() {
            @Override public void ok(AppData.Usuario usuario) {
                Class<?> destino = usuario.perfil == AppData.Perfil.ALMOXARIFE
                        ? HomeAlmoxarifeActivity.class : HomeSolicitanteActivity.class;
                Intent intent = new Intent(LoginActivity.this, destino);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            @Override public void erro(String mensagem) {
                entrar.setEnabled(true);
                Snackbar.make(findViewById(android.R.id.content), mensagem, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("login_email", email.getText() == null ? "" : email.getText().toString());
        out.putString("login_senha", senha.getText() == null ? "" : senha.getText().toString());
    }
}

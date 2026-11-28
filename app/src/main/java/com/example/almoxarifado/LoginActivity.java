package com.example.almoxarifado;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AlmoxActivity {
    TextInputLayout email, senha;
    TextInputEditText e, s;
    com.google.android.material.button.MaterialButton entrar;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);
        email = findViewById(R.id.tilEmail);
        senha = findViewById(R.id.tilSenha);
        e = findViewById(R.id.etEmail);
        s = findViewById(R.id.etSenha);
        if (b != null) {
            e.setText(b.getString("login_email", ""));
            s.setText(b.getString("login_senha", ""));
        }
        entrar = findViewById(R.id.btnEntrar);
        e.addTextChangedListener(new SimpleWatcher(() -> email.setError(null)));
        s.addTextChangedListener(new SimpleWatcher(() -> senha.setError(null)));
        entrar.setOnClickListener(v -> login());
        findViewById(R.id.btnCriarConta).setOnClickListener(v -> go(CadastroContaActivity.class));
        e.setOnEditorActionListener((v, a, event) -> {
            s.requestFocus();
            return true;
        });
        s.setOnEditorActionListener((v, a, event) -> {
            if (a == EditorInfo.IME_ACTION_DONE) login();
            return false;
        });
        AppData.RepositoryProvider.AUTH.restaurar(new AppData.Callback<AppData.Usuario>() {
            @Override public void ok(AppData.Usuario usuario) {
                if (usuario != null) {
                    user = usuario;
                    route(usuario);
                }
            }
            @Override public void erro(String mensagem) {
                snack(mensagem);
            }
        });
    }

    void login() {
        String em = e.getText() == null ? "" : e.getText().toString().trim(), pw = s.getText() == null ? "" : s.getText().toString();
        if (em.isEmpty()) {
            email.setError("Informe o e-mail.");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(em).matches()) {
            email.setError("E-mail inválido.");
            return;
        }
        if (pw.isEmpty()) {
            senha.setError("Informe a senha.");
            return;
        }
        if (pw.length() < 6) {
            senha.setError("A senha deve ter pelo menos 6 caracteres.");
            return;
        }
        entrar.setEnabled(false);
        AppData.RepositoryProvider.AUTH.entrar(em, pw, new AppData.Callback<AppData.Usuario>() {
            @Override public void ok(AppData.Usuario usuario) {
                entrar.setEnabled(true);
                route(usuario);
            }
            @Override public void erro(String mensagem) {
                entrar.setEnabled(true);
                snack(mensagem);
            }
        });
    }

    void route(AppData.Usuario u) {
        if (u.perfil == null) {
            AppData.RepositoryProvider.AUTH.sair();
            snack("Seu perfil de acesso ainda não foi liberado. Fale com o administrador.");
            return;
        }
        Intent i = new Intent(this, u.perfil == AppData.Perfil.ALMOXARIFE ? HomeAlmoxarifeActivity.class : HomeSolicitanteActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("login_email", e.getText() == null ? "" : e.getText().toString());
        out.putString("login_senha", s.getText() == null ? "" : s.getText().toString());
    }
}

class SimpleWatcher implements android.text.TextWatcher {
    final Runnable r;

    SimpleWatcher(Runnable x) {
        r = x;
    }

    public void beforeTextChanged(CharSequence s, int st, int c, int a) {
    }

    public void onTextChanged(CharSequence s, int st, int before, int count) {
        r.run();
    }

    public void afterTextChanged(android.text.Editable e) {
    }
}

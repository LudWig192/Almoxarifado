package com.example.almoxarifado;

import android.os.Bundle;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CadastroContaActivity extends AlmoxActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_cadastro_conta);
        toolbar(R.id.toolbar);
        if (b != null) {
            restore(R.id.etNome, b, "nome");
            restore(R.id.etEmail, b, "email");
            restore(R.id.etSenha, b, "senha");
            restore(R.id.etConfirmar, b, "confirmar");
        }
        findViewById(R.id.btnCriar).setOnClickListener(v -> save());
    }

    void save() {
        String n = text(R.id.etNome), e = text(R.id.etEmail);
        String p = rawText(R.id.etSenha), c = rawText(R.id.etConfirmar);
        if (n.isEmpty()) {
            err(R.id.tilNome, "Informe o nome.");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            err(R.id.tilEmail, "E-mail inválido.");
            return;
        }
        if (p.length() < 6) {
            err(R.id.tilSenha, "A senha deve ter pelo menos 6 caracteres.");
            return;
        }
        if (!p.equals(c)) {
            err(R.id.tilConfirmar, "As senhas não conferem.");
            return;
        }
        android.view.View button = findViewById(R.id.btnCriar);
        button.setEnabled(false);
        AppData.RepositoryProvider.AUTH.cadastrar(n, e, p, new AppData.Callback<AppData.Usuario>() {
            @Override public void ok(AppData.Usuario usuario) {
                button.setEnabled(true);
                androidx.appcompat.app.AlertDialog d = new androidx.appcompat.app.AlertDialog.Builder(CadastroContaActivity.this).setMessage("Conta criada. Aguarde a liberação do perfil pelo administrador.").setPositiveButton("Voltar ao login", (x, w) -> finish()).create();
                d.show();
            }
            @Override public void erro(String mensagem) {
                button.setEnabled(true);
                err(R.id.tilEmail, mensagem);
            }
        });
    }

    String text(int id) {
        return String.valueOf(((TextInputEditText) findViewById(id)).getText()).trim();
    }

    String rawText(int id) {
        CharSequence value = ((TextInputEditText) findViewById(id)).getText();
        return value == null ? "" : value.toString();
    }

    void err(int id, String s) {
        ((TextInputLayout) findViewById(id)).setError(s);
    }

    void restore(int id, Bundle state, String key) {
        ((TextInputEditText) findViewById(id)).setText(state.getString(key, ""));
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("nome", text(R.id.etNome));
        out.putString("email", text(R.id.etEmail));
        out.putString("senha", rawText(R.id.etSenha));
        out.putString("confirmar", rawText(R.id.etConfirmar));
    }
}

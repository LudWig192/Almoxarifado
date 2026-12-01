package com.example.almoxarifado;

import android.os.Bundle;
import android.util.Patterns;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CadastroContaActivity extends AlmoxActivity {
    private TextInputLayout nomeLayout, emailLayout, senhaLayout, confirmarLayout;
    private TextInputEditText nome, email, senha, confirmar;
    private MaterialButton criar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_conta);
        toolbar(R.id.toolbar);
        nomeLayout = findViewById(R.id.tilNome);
        emailLayout = findViewById(R.id.tilEmail);
        senhaLayout = findViewById(R.id.tilSenha);
        confirmarLayout = findViewById(R.id.tilConfirmar);
        nome = findViewById(R.id.etNome);
        email = findViewById(R.id.etEmail);
        senha = findViewById(R.id.etSenha);
        confirmar = findViewById(R.id.etConfirmar);
        criar = findViewById(R.id.btnCriar);
        if (savedInstanceState != null) {
            nome.setText(savedInstanceState.getString("nome", ""));
            email.setText(savedInstanceState.getString("email", ""));
            senha.setText(savedInstanceState.getString("senha", ""));
            confirmar.setText(savedInstanceState.getString("confirmar", ""));
        }
        criar.setOnClickListener(v -> cadastrar());
    }

    private void cadastrar() {
        nomeLayout.setError(null);
        emailLayout.setError(null);
        senhaLayout.setError(null);
        confirmarLayout.setError(null);
        String nomeTexto = texto(nome, true);
        String emailTexto = texto(email, true);
        String senhaTexto = texto(senha, false);
        String confirmarTexto = texto(confirmar, false);
        if (nomeTexto.isEmpty()) {
            nomeLayout.setError("Informe seu nome.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(emailTexto).matches()) {
            emailLayout.setError("Informe um e-mail válido.");
            return;
        }
        if (senhaTexto.length() < 6) {
            senhaLayout.setError("A senha deve ter pelo menos 6 caracteres.");
            return;
        }
        if (!senhaTexto.equals(confirmarTexto)) {
            confirmarLayout.setError("As senhas não coincidem.");
            return;
        }
        criar.setEnabled(false);
        AppData.RepositoryProvider.AUTH.cadastrar(nomeTexto, emailTexto, senhaTexto, new AppData.Callback<AppData.Usuario>() {
            @Override public void ok(AppData.Usuario usuario) {
                criar.setEnabled(true);
                new androidx.appcompat.app.AlertDialog.Builder(CadastroContaActivity.this)
                        .setMessage("Conta criada. Aguarde a liberação do seu perfil pelo administrador.")
                        .setPositiveButton("Voltar ao login", (dialog, which) -> finish())
                        .show();
            }
            @Override public void erro(String mensagem) {
                criar.setEnabled(true);
                Snackbar.make(findViewById(android.R.id.content), mensagem, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private String texto(TextInputEditText campo, boolean trim) {
        String valor = campo.getText() == null ? "" : campo.getText().toString();
        return trim ? valor.trim() : valor;
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("nome", texto(nome, true));
        out.putString("email", texto(email, true));
        out.putString("senha", texto(senha, false));
        out.putString("confirmar", texto(confirmar, false));
    }
}

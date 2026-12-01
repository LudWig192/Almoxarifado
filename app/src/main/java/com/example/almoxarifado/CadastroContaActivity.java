package com.example.almoxarifado;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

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
        criar.setOnClickListener(v -> cadastrar());
    }

    private void cadastrar() {
        nomeLayout.setError(null);
        emailLayout.setError(null);
        senhaLayout.setError(null);
        confirmarLayout.setError(null);

        String nomeTexto = texto(nome);
        String emailTexto = texto(email);
        String senhaTexto = textoBruto(senha);
        String confirmarTexto = textoBruto(confirmar);

        if (nomeTexto.isEmpty()) {
            nomeLayout.setError("Informe seu nome.");
            return;
        }
        if (emailTexto.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(emailTexto).matches()) {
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
            @Override
            public void ok(AppData.Usuario usuario) {
                Toast.makeText(CadastroContaActivity.this,
                        "Conta criada. Aguarde a liberação do seu perfil para entrar.", Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void erro(String mensagem) {
                criar.setEnabled(true);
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

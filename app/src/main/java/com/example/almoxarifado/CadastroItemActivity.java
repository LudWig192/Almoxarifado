package com.example.almoxarifado;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CadastroItemActivity extends AlmoxActivity {
    boolean editando;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        gate(AppData.Perfil.ALMOXARIFE);
        if (isFinishing()) return;
        setContentView(R.layout.activity_cadastro_item);
        toolbar(R.id.toolbar);
        AutoCompleteTextView u = findViewById(R.id.actUnidade);
        String[] units = {"UN", "CX", "PAR", "KG", "M", "L"};
        u.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, units));
        String code = getIntent().getStringExtra(CODIGO);
        AppData.Item old = code == null ? null : AppData.RepositoryProvider.ITENS.buscar(code);
        if (old != null) {
            editando = true;
            ((com.google.android.material.appbar.MaterialToolbar) findViewById(R.id.toolbar)).setTitle("Editar item");
            ((TextInputEditText) findViewById(R.id.etCodigo)).setText(old.codigoBarras);
            findViewById(R.id.etCodigo).setEnabled(false);
            ((TextInputEditText) findViewById(R.id.etDescricao)).setText(old.descricao);
            u.setText(old.unidade, false);
            ((TextInputEditText) findViewById(R.id.etLocal)).setText(old.local);
            ((TextInputEditText) findViewById(R.id.etSaldo)).setText(String.valueOf(old.saldo));
            findViewById(R.id.etSaldo).setEnabled(false);
            ((TextInputEditText) findViewById(R.id.etMinimo)).setText(String.valueOf(old.minimo));
        } else if (code != null) ((TextInputEditText) findViewById(R.id.etCodigo)).setText(code);
        if (b != null) {
            editando = b.getBoolean("editando", editando);
            restoreText(R.id.etCodigo, b, "codigo");
            restoreText(R.id.etDescricao, b, "descricao");
            u.setText(b.getString("unidade", ""), false);
            restoreText(R.id.etLocal, b, "local");
            restoreText(R.id.etSaldo, b, "saldo");
            restoreText(R.id.etMinimo, b, "minimo");
            findViewById(R.id.etCodigo).setEnabled(!editando);
            findViewById(R.id.etSaldo).setEnabled(!editando);
            if (editando) ((com.google.android.material.appbar.MaterialToolbar) findViewById(R.id.toolbar)).setTitle("Editar item");
        }
        ((TextInputLayout) findViewById(R.id.tilCodigo)).setEndIconOnClickListener(v -> {
            Intent i = new Intent(this, ScannerActivity.class);
            i.putExtra(MODO, ESCOLHER_ITEM);
            startActivityForResult(i, 62);
        });
        findViewById(R.id.btnSalvar).setOnClickListener(v -> save());
    }

    String s(int id) {
        return String.valueOf(((TextInputEditText) findViewById(id)).getText()).trim();
    }

    void error(int id, String m) {
        ((TextInputLayout) findViewById(id)).setError(m);
    }

    void restoreText(int id, Bundle state, String key) {
        ((TextInputEditText) findViewById(id)).setText(state.getString(key, ""));
    }

    void save() {
        String c = s(R.id.etCodigo), d = s(R.id.etDescricao), u = ((AutoCompleteTextView) findViewById(R.id.actUnidade)).getText().toString(), l = s(R.id.etLocal);
        if (c.isEmpty() || !c.matches("\\d+")) {
            error(R.id.tilCodigo, "Informe um código válido.");
            return;
        }
        if (d.isEmpty()) {
            error(R.id.tilDescricao, "Informe a descrição.");
            return;
        }
        if (u.isEmpty()) {
            error(R.id.tilUnidade, "Escolha a unidade.");
            return;
        }
        if (l.isEmpty()) {
            error(R.id.tilLocal, "Informe a localização.");
            return;
        }
        Integer saldo = parseNumero(s(R.id.etSaldo), 0);
        Integer min = parseNumero(s(R.id.etMinimo), 0);
        if (saldo == null) {
            error(R.id.tilSaldo, "Informe um número entre 0 e 1.000.000.");
            return;
        }
        if (min == null) {
            error(R.id.tilMinimo, "Informe um número entre 0 e 1.000.000.");
            return;
        }
        AppData.Item item = new AppData.Item(c, d, u, l, saldo, min);
        android.view.View button = findViewById(R.id.btnSalvar);
        button.setEnabled(false);
        AppData.RepositoryProvider.ITENS.salvar(item, editando, new AppData.Callback<Void>() {
            @Override public void ok(Void ignored) {
                button.setEnabled(true);
                snack(editando ? "Item atualizado." : "Item cadastrado.");
                finish();
            }
            @Override public void erro(String mensagem) {
                button.setEnabled(true);
                error(R.id.tilCodigo, mensagem);
            }
        });
    }

    @Override
    protected void onActivityResult(int r, int c, Intent d) {
        super.onActivityResult(r, c, d);
        if (c == RESULT_OK && d != null)
            ((TextInputEditText) findViewById(R.id.etCodigo)).setText(d.getStringExtra(CODIGO));
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("editando", editando);
        out.putString("codigo", s(R.id.etCodigo));
        out.putString("descricao", s(R.id.etDescricao));
        out.putString("unidade", ((AutoCompleteTextView) findViewById(R.id.actUnidade)).getText().toString());
        out.putString("local", s(R.id.etLocal));
        out.putString("saldo", s(R.id.etSaldo));
        out.putString("minimo", s(R.id.etMinimo));
    }
}

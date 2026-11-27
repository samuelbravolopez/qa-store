package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpWebViewScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Central de Ajuda & Termos",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Contexto Híbrido (WebView)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("webview_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Voltar do WebView"
                    )
                }
            },
            actions = {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .testTag("webview_native_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "WEBVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("help_webview_container"),
            factory = { context ->
                WebView.setWebContentsDebuggingEnabled(true)
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    loadDataWithBaseURL(
                        "https://qastore.local/",
                        WEBVIEW_HELP_HTML,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            }
        )
    }
}

private val WEBVIEW_HELP_HTML = """
<!DOCTYPE html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>QA Store - Ajuda e Termos</title>
  <style>
    body {
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      background-color: #f8fafc;
      color: #0f172a;
      margin: 0;
      padding: 20px;
      line-height: 1.5;
    }
    .card {
      background: #ffffff;
      border: 1px solid #cbd5e1;
      border-radius: 16px;
      padding: 18px;
      margin-bottom: 16px;
      box-shadow: 0 2px 8px rgba(15, 23, 42, 0.05);
    }
    .badge {
      display: inline-block;
      background: #e0e7ff;
      color: #312e81;
      font-size: 12px;
      font-weight: 700;
      padding: 4px 10px;
      border-radius: 999px;
      margin-bottom: 8px;
    }
    h1 { font-size: 20px; margin: 6px 0 8px; }
    h2 { font-size: 16px; margin: 0 0 10px; color: #1e1b4b; }
    p { font-size: 14px; color: #475569; margin: 0 0 12px; }
    label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 6px; }
    input[type="text"], select {
      width: 100%;
      box-sizing: border-box;
      padding: 12px;
      border: 1.5px solid #cbd5e1;
      border-radius: 10px;
      font-size: 14px;
      margin-bottom: 14px;
      background: #fff;
    }
    .checkbox-row {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 16px;
      font-size: 14px;
    }
    .checkbox-row input { width: 20px; height: 20px; }
    button {
      width: 100%;
      background-color: #4f46e5;
      color: #ffffff;
      border: none;
      border-radius: 12px;
      padding: 14px;
      font-size: 15px;
      font-weight: 700;
      cursor: pointer;
    }
    button:active { background-color: #4338ca; }
    #web-result-message {
      margin-top: 14px;
      padding: 12px;
      border-radius: 10px;
      display: none;
      font-size: 14px;
      font-weight: 600;
    }
    .success { background: #d1fae5; color: #064e3b; border: 1px solid #10b981; }
    .error { background: #fee2e2; color: #7f1d1d; border: 1px solid #ef4444; }
    code { background: #f1f5f9; padding: 2px 6px; border-radius: 6px; font-size: 12px; }
  </style>
</head>
<body>
  <div class="card">
    <span class="badge">WEBVIEW CONTEXT</span>
    <h1 id="web-title">Termos de Uso &amp; Suporte Web</h1>
    <p>
      Esta página roda dentro de um <strong>WebView nativo</strong> com depuração habilitada
      (<code>setWebContentsDebuggingEnabled(true)</code>) para prática de troca de contexto no Appium
      (<code>NATIVE_APP</code> &rarr; <code>WEBVIEW</code>).
    </p>
  </div>

  <div class="card">
    <h2>Solicitar Suporte ou Validar Cupom Web</h2>
    <label for="web-topic-select">Assunto</label>
    <select id="web-topic-select" name="topic">
      <option value="suporte">Dúvida sobre Automação Appium</option>
      <option value="pedido">Acompanhamento de Pedido</option>
      <option value="lgpd">Termos de Uso e Privacidade</option>
    </select>

    <label for="web-email-input">E-mail para resposta</label>
    <input id="web-email-input" type="text" placeholder="Ex: aluno@qastore.com" />

    <div class="checkbox-row">
      <input id="web-terms-checkbox" type="checkbox" />
      <label for="web-terms-checkbox" style="margin: 0; font-weight: 400;">
        Li e aceito os Termos de Uso da QA Store
      </label>
    </div>

    <button id="web-submit-button" type="button" onclick="submitWebForm()">
      Enviar Solicitação Web
    </button>

    <div id="web-result-message" role="status"></div>
  </div>

  <div class="card">
    <h2>Resumo dos Termos de Uso (Lab)</h2>
    <p>1. Os produtos exibidos na QA Store são itens fictícios destinados exclusivamente a treinamento de QA/SDET.</p>
    <p>2. Use o cupom <code>QASTORE10</code> no carrinho ou leitor de câmera para testar descontos de 10%.</p>
  </div>

  <script>
    function submitWebForm() {
      var email = document.getElementById('web-email-input').value.trim();
      var accepted = document.getElementById('web-terms-checkbox').checked;
      var topic = document.getElementById('web-topic-select').value;
      var result = document.getElementById('web-result-message');

      result.style.display = 'block';
      if (!email) {
        result.className = 'error';
        result.textContent = 'Por favor, preencha o e-mail no formulário web.';
        return;
      }
      if (!accepted) {
        result.className = 'error';
        result.textContent = 'Aceite os Termos de Uso antes de enviar.';
        return;
      }
      result.className = 'success';
      result.textContent = 'Solicitação (' + topic + ') enviada com sucesso para ' + email + '!';
    }
  </script>
</body>
</html>
""".trimIndent()

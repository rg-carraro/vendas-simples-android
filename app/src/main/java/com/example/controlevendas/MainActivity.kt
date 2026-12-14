package com.example.controlevendas

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.RectF
import android.media.ExifInterface
import android.graphics.Canvas
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.io.FileOutputStream
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.TextViewCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.OnBackPressedCallback
import android.view.KeyEvent
import android.view.WindowManager
import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    // Os tokens são resolvidos por recursos qualificados e acompanham o tema do sistema.
    private val corFundo get() = getColor(R.color.color_app_background)
    private val corSuperficie get() = getColor(R.color.color_surface)
    private val corSuperficieVariante get() = getColor(R.color.color_surface_variant)
    private val corPrimaria get() = getColor(R.color.color_primary)
    private val corOnPrimaria get() = getColor(R.color.color_on_primary)
    private val corPrimariaEscura get() = getColor(R.color.color_primary_variant)
    private val corDestaque get() = getColor(R.color.color_secondary)
    private val corTexto get() = getColor(R.color.color_text_primary)
    private val corTextoSecundario get() = getColor(R.color.color_text_secondary)
    private val corBorda get() = getColor(R.color.color_outline)
    private val corQuitado get() = getColor(R.color.color_status_paid_surface)
    private val corVencido get() = getColor(R.color.color_status_overdue_surface)
    private val corStatusQuitadoTexto get() = getColor(R.color.color_status_paid_text)
    private val corStatusVencidoTexto get() = getColor(R.color.color_status_overdue_text)
    private val corStatusParcialTexto get() = getColor(R.color.color_status_partial_text)
    private val corStatusParcialFundo get() = getColor(R.color.color_status_partial_surface)
    private val corStatusAbertoTexto get() = getColor(R.color.color_status_open_text)
    private val corStatusAbertoFundo get() = getColor(R.color.color_status_open_surface)
    private val corErroTexto get() = getColor(R.color.color_error_text)
    private val corErroFundo get() = getColor(R.color.color_error_surface)
    private val corErroContorno get() = getColor(R.color.color_error_outline)

    private lateinit var content: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var localDb: LocalDatabase
    // Até o Billing real, o repositório local permanece FREE; portanto o backup não é exposto.
    private val billingEntitlement = BillingEntitlementRepository()
    private lateinit var billingGateway: PlayBillingGateway
    private val entitlementRepository: EntitlementRepository = billingEntitlement
    private var fullAccessPrice: String? = null
    private lateinit var backupManager: BackupManager
    private val fotosRascunho = mutableListOf<ByteArray>()
    private var listaFotosRascunho: LinearLayout? = null
    private var arquivoCamera: File? = null

    private val permitirAvisos = registerForActivityResult(ActivityResultContracts.RequestPermission()) { autorizado ->
        if (autorizado) atualizarAvisosSemInterromperTela()
        else Toast.makeText(this, "Avisos desativados. Seus dados continuam disponíveis.", Toast.LENGTH_LONG).show()
    }

    private val selecionarFotos = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (listaFotosRascunho != null) {
            uris.forEach { adicionarFotoRascunho(it) }
        }
    }
    private val fotografarProduto = registerForActivityResult(ActivityResultContracts.TakePicture()) { sucesso ->
        val arquivo = arquivoCamera
        arquivoCamera = null
        if (sucesso && arquivo != null && listaFotosRascunho != null) {
            adicionarFotoRascunho(Uri.fromFile(arquivo))
        }
        arquivo?.delete()
    }
    private val criarArquivoBackup = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri == null) return@registerForActivityResult
        backupManager.createBackup(uri, localDb, entitlementRepository.currentState(localDb.totalVendas())).onSuccess { Toast.makeText(this, "Backup realizado com sucesso.", Toast.LENGTH_LONG).show() }
            .onFailure { Toast.makeText(this, mensagemFalhaBackup(it), Toast.LENGTH_LONG).show() }
    }
    private val abrirArquivoBackup = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@registerForActivityResult
        backupManager.validate(uri).onFailure { Toast.makeText(this, mensagemFalhaBackup(it), Toast.LENGTH_LONG).show(); return@registerForActivityResult }
        MaterialAlertDialogBuilder(this).setTitle("Restaurar backup")
            .setMessage("Restaurar este backup substituirá os dados atuais do Vendas Simples. Deseja continuar?")
            .setNegativeButton("Cancelar", null).setPositiveButton("Restaurar") { _, _ ->
                backupManager.restore(uri, localDb, entitlementRepository.currentState(localDb.totalVendas())).onSuccess {
                    localDb = LocalDatabase(this)
                    atualizarCabecalhoNegocio()
                    carregarRelatorio { abrirMenuPrincipal() }
                    Toast.makeText(this, "Backup restaurado com sucesso.", Toast.LENGTH_LONG).show()
                }.onFailure {
                    localDb.close()
                    if (backupManager.recoverPendingRestore().isFailure) {
                        Toast.makeText(this, "Não foi possível recuperar a restauração. Libere espaço e reabra o aplicativo.", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        localDb = LocalDatabase(this)
                        atualizarCabecalhoNegocio()
                        Toast.makeText(this, mensagemFalhaBackup(it), Toast.LENGTH_LONG).show()
                    }
                }
            }.show()
    }
    private val criarArquivoProjecaoCsv = registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri == null) return@registerForActivityResult
        val month = mesDashboardSelecionado ?: financialReportPreferences.selectedMonth() ?: mesAtual
        runCatching {
            salvarProjecaoCsvNoUri(uri, month)
        }.onSuccess {
            Toast.makeText(this, "Previsão CSV de $month salva.", Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(this, "Erro ao salvar previsão CSV.", Toast.LENGTH_LONG).show()
        }
    }

    private var vendasCache: List<VendaRelatorio> = emptyList()
    private lateinit var setaVoltar: ImageButton
    private var voltarDaTela: (() -> Unit)? = null
    private val voltarCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() { voltarDaTela?.invoke() }
    }
    private var telaAtual = "menu"
    private var origemDetalheFinanceiro = "dashboard"
    private var metricaDetalheFinanceiro = "vendido"
    private var mesResumoSelecionado: String? = null
    private var mesDashboardSelecionado: String? = null

    private var filtroInicio: String? = null
    private var filtroFim: String? = null
    private var filtrarAReceber = false
    private var filtroCliente: String = ""
    private var filtroClienteResumo: String = ""

    private var relatorioInicio: String? = null
    private var relatorioFim: String? = null

    private val businessPreferences by lazy { BusinessPreferences(this) }
    private val financialReportPreferences by lazy { FinancialReportPreferences(this) }
    private lateinit var businessTitle: TextView
    private val moeda = CurrencyFormatter()

    private fun selecionarMesFinanceiro(month: String) {
        mesDashboardSelecionado = month
        mesResumoSelecionado = month
        financialReportPreferences.selectMonth(month)
    }

    private fun parseCentavos(texto: String): Long? {
        val normalizado = texto.trim().replace(".", "").replace(",", ".")
        return normalizado.toBigDecimalOrNull()?.movePointRight(2)?.setScale(0, java.math.RoundingMode.HALF_UP)?.longValueExact()
    }

    private fun decimalText(cents: Long): String = java.math.BigDecimal(cents).movePointLeft(2).toPlainString().replace('.', ',')
    private val handler = Handler(Looper.getMainLooper())

    private val hoje: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale("pt", "BR")).format(Date())

    private val mesAtual: String
        get() = SimpleDateFormat("yyyy-MM", Locale("pt", "BR")).format(Date())

    private val autoRefreshRunnable = object : Runnable {
        override fun run() {
            carregarRelatorio {
                when (telaAtual) {
                    "vendas" -> abrirListaVendas()
                    "dashboard" -> abrirDashboardFinanceiro()
                    "financeiro_detalhe" ->
                        abrirDetalhamentoFinanceiro(origemDetalheFinanceiro, metricaDetalheFinanceiro)
                    "resumo_clientes" -> abrirResumoClientes()
                    "resumo_periodo" -> abrirResumoPeriodo()
                    "resumo_mes" -> abrirResumoMes()
                    "sobre" -> abrirSobreAplicativo()
                    else -> abrirMenuPrincipal()
                }
            }
            handler.postDelayed(this, 5 * 60 * 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, voltarCallback)
        backupManager = BackupManager(this)
        if (backupManager.recoverPendingRestore().isFailure) {
            Toast.makeText(this, "Não foi possível recuperar a restauração. Libere espaço e reabra o aplicativo.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        localDb = LocalDatabase(this)
        billingGateway = PlayBillingGateway(this, object : PlayBillingGateway.Events {
            override fun onState(state: EntitlementState) {
                Log.d("PlayBillingGateway", "entitlement=$state")
                billingEntitlement.billingState = state
                runOnUiThread { if (telaAtual == "menu") abrirMenuPrincipal() }
            }
            override fun onProduct(details: com.android.billingclient.api.ProductDetails?) { runOnUiThread { fullAccessPrice = details?.oneTimePurchaseOfferDetails?.formattedPrice?.takeIf { it.isNotBlank() } } }
            override fun onMessage(message: String) { runOnUiThread { Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show() } }
        })
        billingGateway.connect()
        montarTela()
        criarCanalNotificacoes()
        carregarRelatorio {
            abrirMenuPrincipal()
            if (!businessPreferences.initialSetupOffered) {
                businessPreferences.markSetupOffered()
                abrirConfiguracaoNegocio(primeiroUso = true)
            }
        }
        handler.postDelayed(autoRefreshRunnable, 5 * 60 * 1000L)
    }

    override fun onDestroy() {
        handler.removeCallbacks(autoRefreshRunnable)
        if (::billingGateway.isInitialized) billingGateway.disconnect()
        super.onDestroy()
    }

    private fun configurarRetorno(acao: (() -> Unit)?) {
        voltarDaTela = acao
        voltarCallback.isEnabled = acao != null
        if (::setaVoltar.isInitialized) setaVoltar.visibility = if (acao == null) View.GONE else View.VISIBLE
    }

    private fun montarTela() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val root = FrameLayout(this).apply {
            setBackgroundColor(corFundo)
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val seguros = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(seguros.left, seguros.top, seguros.right, maxOf(seguros.bottom, teclado.bottom))
            insets
        }

        val mainContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(Color.TRANSPARENT)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(10), dp(10), dp(12))
            background = fundoArredondadoComBorda(corSuperficie, 28f, corBorda)
        }

        setaVoltar = ImageButton(this).apply {
            setImageResource(R.drawable.ic_back)
            imageTintList = android.content.res.ColorStateList.valueOf(corPrimariaEscura)
            background = fundoArredondado(corSuperficie, 20f)
            contentDescription = "Voltar à tela anterior"
            setPadding(dp(12), dp(12), dp(12), dp(12))
            visibility = View.GONE
            setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
        header.addView(setaVoltar, LinearLayout.LayoutParams(dp(48), dp(48)))

        val titulo = TextView(this).apply {
            text = "Vendas Simples"
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            textSize = if (resources.configuration.screenWidthDp < 360 || resources.configuration.fontScale > 1.3f) 18f else 22f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(corPrimariaEscura)
        }

        businessTitle = texto("", 14f, false).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTextColor(corPrimariaEscura)
        }
        atualizarCabecalhoNegocio()

        val subtitulo = TextView(this).apply {
            text = "Seu controle de vendas"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(corDestaque)
        }

        val marca = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(titulo)
            addView(businessTitle)
            addView(subtitulo)
        }
        header.addView(marca, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val moreButton = TextView(this).apply {
            text = "⋮"
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 30f)
            gravity = Gravity.CENTER
            setTextColor(corPrimariaEscura)
            contentDescription = "Mais opções"
            setPadding(0, 0, 0, 0)
            isClickable = true
            isFocusable = true
            setOnClickListener { ancora -> criarMenuOpcoes(ancora).show() }
        }
        header.addView(moreButton, LinearLayout.LayoutParams(dp(48), dp(48)))



        statusText = TextView(this).apply {
            text = if (entitlementRepository.currentState(localDb.totalVendas()) == EntitlementState.FULL_ACCESS) "" else "Até 30 vendas grátis • Sem mensalidade"
            textSize = 14f
            setTextColor(corTextoSecundario)
            setPadding(dp(4), dp(12), dp(4), dp(8))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            setPadding(0, 0, 0, dp(8))
            setBackgroundColor(Color.TRANSPARENT)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(8))
            setBackgroundColor(Color.TRANSPARENT)
        }

        scroll.addView(content)

        mainContainer.addView(
            header,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, dp(8))
            }
        )

        mainContainer.addView(statusText)

        mainContainer.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            mainContainer,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)
        ViewCompat.requestApplyInsets(root)
    }

    private fun criarMenuOpcoes(ancora: View): PopupMenu {
        return PopupMenu(this@MainActivity, ancora).apply {
                    val state = entitlementRepository.currentState(localDb.totalVendas())
                    menu.add("Personalizar negócio").setOnMenuItemClickListener {
                        abrirConfiguracaoNegocio()
                        true
                    }
                    menu.add(DeveloperContact.menuLabel).setOnMenuItemClickListener {
                        abrirSobreAplicativo()
                        true
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        menu.add("Ativar avisos de vencimento").setOnMenuItemClickListener {
                            permitirAvisos.launch(Manifest.permission.POST_NOTIFICATIONS)
                            true
                        }
                    }
                    menu.add("Exportar CSV").setOnMenuItemClickListener {
                        exportarCsvResumo(vendasCache, "vendas_simples.csv")
                        true
                    }
                    if (state == EntitlementState.FULL_ACCESS) {
                        menu.add("Fazer backup").setOnMenuItemClickListener {
                            criarArquivoBackup.launch("VendasSimples_Backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.db")
                            true
                        }
                        menu.add("Restaurar backup").setOnMenuItemClickListener {
                            abrirArquivoBackup.launch(arrayOf("application/octet-stream", "application/x-sqlite3", "application/vnd.sqlite3"))
                            true
                        }
                        menu.add("Licença ativada")
                    } else {
                        val preco = fullAccessPrice ?: "preço indisponível"
                        val rotuloLicenca = if (fullAccessPrice == null) "Licença indisponível" else "Licença — $preco"
                        menu.add(rotuloLicenca).apply { isEnabled = fullAccessPrice != null }.setOnMenuItemClickListener {
                            billingGateway.buy(this@MainActivity)
                            true
                        }
                    }
                    setOnMenuItemClickListener {
                        false
                    }
        }
    }

    private fun abrirMenuPrincipal() {
        telaAtual = "menu"
        configurarRetorno(null)
        content.removeAllViews()
        statusText.text = "Menu Principal"

        val linha1 = linhaBotoes()
        linha1.addView(botaoQuadrado("Nova", "Venda", 1f) { abrirNovaVendaOuDesbloqueio() })
        linha1.addView(botaoQuadrado("Vendas", "Lista", 1f) { abrirListaVendas() })
        content.addView(linha1)

        val linha2 = linhaBotoes()
        linha2.addView(botaoQuadrado("Clientes", "Histórico", 1f) { abrirResumoClientes() })
        linha2.addView(botaoQuadrado("Financeiro", "Relatórios", 1f) { abrirDashboardFinanceiro() })
        content.addView(linha2)

    }

    private fun abrirSobreAplicativo() {
        telaAtual = "sobre"
        configurarRetorno { abrirMenuPrincipal() }
        content.removeAllViews()
        statusText.text = DeveloperContact.menuLabel

        val identity = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = fundoArredondadoComBorda(corSuperficie, 22f, corBorda)
            contentDescription = "Ícone e identificação do Vendas Simples"
        }
        identity.addView(ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            contentDescription = "Ícone do Vendas Simples"
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(72), dp(72)))
        val identityText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
            addView(texto(DeveloperContact.appName, 21f, true).apply {
                setTextColor(corPrimariaEscura)
            })
            addView(texto(DeveloperContact.subtitle, 15f, false).apply {
                setTextColor(corDestaque)
                setPadding(0, dp(3), 0, 0)
            })
            addView(texto(DeveloperContact.versionLabel(installedVersionName()), 14f, false).apply {
                setTextColor(corTextoSecundario)
                setPadding(0, dp(5), 0, 0)
            })
        }
        identity.addView(identityText, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        content.addView(identity, margemCard())

        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = fundoArredondadoComBorda(corSuperficie, 22f, corBorda)
            addView(texto("Sobre", 15f, true).apply { setTextColor(corPrimariaEscura) })
            addView(texto(DeveloperContact.description, 15f, false).apply {
                setPadding(0, dp(7), 0, 0)
            })
        }, margemCard())

        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = fundoArredondadoComBorda(corSuperficie, 22f, corBorda)
            addView(texto("Desenvolvedor: ${DeveloperContact.developerName}", 15f, true))
            addView(texto("E-mail: ${DeveloperContact.email}", 15f, false).apply {
                setPadding(0, dp(7), 0, 0)
            })
        }, margemCard())

        content.addView(botaoVoltar(DeveloperContact.contactAction) { iniciarContatoDesenvolvedor() })
        content.addView(botaoVoltar(DeveloperContact.privacyAction) { abrirPoliticaPrivacidade() })
    }

    private fun installedVersionName(): String? =
        runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull()

    private fun criarIntentContatoDesenvolvedor(): Intent =
        Intent(Intent.ACTION_SENDTO, DeveloperContact.mailtoUri(installedVersionName()).toUri())

    private fun iniciarContatoDesenvolvedor() {
        executarIntentContato { intent -> startActivity(intent) }
    }

    private fun executarIntentContato(abrir: (Intent) -> Unit): AlertDialog? {
        try {
            abrir(criarIntentContatoDesenvolvedor())
            return null
        } catch (_: Exception) {
            return mostrarContatoIndisponivel()
        }
    }

    private fun mostrarContatoIndisponivel(): AlertDialog = MaterialAlertDialogBuilder(this)
            .setTitle("E-mail indisponível")
            .setMessage("Nenhum aplicativo de e-mail compatível foi encontrado. Você pode copiar o endereço do desenvolvedor.")
            .setNegativeButton("Fechar", null)
            .setPositiveButton("Copiar e-mail") { _, _ ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("E-mail do desenvolvedor", DeveloperContact.email))
                Toast.makeText(this, "E-mail copiado.", Toast.LENGTH_SHORT).show()
            }
            .create().apply { show() }

    private fun mensagemFalhaBackup(failure: Throwable): String =
        if (failure is BackupRejected) failure.message.orEmpty()
        else "Não foi possível concluir o backup. Verifique o arquivo, o acesso e o espaço disponível. Seus dados atuais foram preservados."

    private fun abrirPoliticaPrivacidade(): AlertDialog? {
        return try {
            val html = assets.open("privacy_policy.html").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val policy = texto(android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_LEGACY).toString(), 14f, false).apply {
                setPadding(dp(20), dp(8), dp(20), dp(8))
                setTextIsSelectable(true)
            }
            MaterialAlertDialogBuilder(this).setTitle("Política de Privacidade")
                .setView(ScrollView(this).apply { addView(policy) })
                .setPositiveButton("Fechar", null)
                .setNeutralButton("Abrir site", null).create().apply {
                    setOnShowListener {
                        getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                            val opened = PrivacyPolicy.openWeb(PrivacyPolicy.officialUrl) { url ->
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
                            }
                            if (!opened) Toast.makeText(this@MainActivity, "Não foi possível abrir o navegador. A política continua disponível nesta tela.", Toast.LENGTH_LONG).show()
                        }
                    }
                    show()
                }
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível abrir a política de privacidade. Tente novamente.", Toast.LENGTH_LONG).show()
            null
        }
    }

    private fun atualizarCabecalhoNegocio() {
        val nome = businessPreferences.businessName
        businessTitle.text = nome
        businessTitle.contentDescription = if (nome.isEmpty()) null else "Nome do negócio: $nome"
        businessTitle.visibility = if (nome.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun abrirConfiguracaoNegocio(primeiroUso: Boolean = false) {
        val nome = campo("Nome do negócio").apply {
            setText(businessPreferences.businessName)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS
            filters = arrayOf(android.text.InputFilter.LengthFilter(BusinessIdentity.MAX_NAME_LENGTH))
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), dp(8))
            addView(texto("Personalize a tela inicial, as mensagens e os PDFs. Deixe vazio para usar Vendas Simples. Você pode alterar depois nas configurações.", 14f, false))
            addView(campoRotulado("Nome do negócio:", nome))
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(if (primeiroUso) "Como se chama seu negócio?" else "Nome do negócio")
            .setView(ScrollView(this).apply { addView(layout) })
            .setPositiveButton("Salvar") { _, _ ->
                businessPreferences.businessName = nome.text.toString()
                atualizarCabecalhoNegocio()
            }
            .setNegativeButton(if (primeiroUso) "Agora não" else "Cancelar", null)
            .show()
    }

    private fun adicionarDashboardCompacto() {
        val vendasMes = vendasCache.filter { (it.data_venda ?: "").startsWith(mesAtual) }
        val totalReceber = vendasCache.sumOf { it.saldo }
        val vencidas = vendasCache.count { estaVencida(it) }
        val recebidasMes = vendasMes.sumOf { it.total_pago }

        val linha1 = linhaBotoes()
        linha1.addView(cardDashboard("Recebido Mês", moeda.format(recebidasMes), 1f))
        linha1.addView(cardDashboard("A Receber", moeda.format(totalReceber), 1f))
        content.addView(linha1)

        val linha2 = linhaBotoes()
        linha2.addView(cardDashboard("Cards Vencidos", vencidas.toString(), 1f))
        linha2.addView(cardDashboard("Cards Totais", vendasCache.size.toString(), 1f))
        content.addView(linha2)
    }

    private fun vendasFiltradas(): List<VendaRelatorio> {
        return vendasCache.filter { venda ->
            val data = venda.data_venda ?: ""
            val okInicio = filtroInicio?.let { data >= it } ?: true
            val okFim = filtroFim?.let { data <= it } ?: true
            val okReceber = if (filtrarAReceber) venda.saldo > 0L else true
            val termo = filtroCliente.trim()
            val okPesquisa = termo.isBlank() ||
                    (venda.nome_cliente ?: "").contains(termo, ignoreCase = true) ||
                    (venda.descricao ?: "").contains(termo, ignoreCase = true) ||
                    (venda.data_venda ?: "").contains(termo, ignoreCase = true) ||
                    (venda.data_vencimento ?: "").contains(termo, ignoreCase = true) ||
                    moeda.format(venda.valor_total).contains(termo, ignoreCase = true)
            okInicio && okFim && okReceber && okPesquisa
        }
    }

    private fun abrirListaVendas() {
        telaAtual = "vendas"
        content.removeAllViews()
        val lista = vendasFiltradas().sortedByDescending { it.data_vencimento ?: "" }
        statusText.text = "Lista De Vendas | ${lista.size} Cards"

        configurarRetorno { abrirMenuPrincipal() }

        val pesquisaCliente = campo("Pesquisar Cliente").apply {
            setText(filtroCliente)
            setSingleLine(true)
            setOnEditorActionListener { _, _, _ ->
                filtroCliente = text.toString()
                abrirListaVendas()
                true
            }
        }
        val campoPesquisa = pesquisaCliente.apply {
            minHeight = dp(48)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                .apply { setMargins(0, 0, dp(8), 0) }
        }
        val aplicarPesquisa = botaoVoltar("Aplicar") {
            filtroCliente = pesquisaCliente.text.toString()
            abrirListaVendas()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(5), 0, dp(5)) }
            minWidth = 0
            minHeight = dp(48)
            setPadding(dp(10), dp(6), dp(10), dp(6))
        }
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(campoPesquisa)
            addView(aplicarPesquisa)
        })

        if (filtroInicio != null || filtroFim != null || filtrarAReceber || filtroCliente.isNotBlank()) {
            content.addView(botaoVoltar("Limpar Filtros") {
                filtroInicio = null
                filtroFim = null
                filtrarAReceber = false
                filtroCliente = ""
                abrirListaVendas()
            })
        }

        val filtroData = botaoFiltro("Data", filtroInicio != null || filtroFim != null) { abrirFiltroPeriodoVendas() }
        val filtroReceber = botaoFiltro("A receber", filtrarAReceber) {
            filtrarAReceber = !filtrarAReceber
            abrirListaVendas()
        }
        content.addView(linhaResponsiva(filtroData, filtroReceber))

        if (filtroInicio != null || filtroFim != null || filtrarAReceber || filtroCliente.isNotBlank()) {
            if (filtroInicio != null || filtroFim != null) {
                content.addView(texto("Filtro: ${BrazilianDates.display(filtroInicio ?: "...")} até ${BrazilianDates.display(filtroFim ?: "...")}", 13f, false))
            }
            if (filtroCliente.isNotBlank()) {
                content.addView(texto("Pesquisa: $filtroCliente", 13f, false))
            }
        }

        if (lista.isEmpty()) {
            content.addView(texto("Nenhuma Venda Encontrada.", 16f, false))
            return
        }

        lista.forEach { adicionarCardVenda(it) }
    }

    private fun abrirFiltroPeriodoVendas() {
        abrirDialogPeriodo("Filtrar Por Data Da Venda", filtroInicio, filtroFim) { inicio, fim ->
            filtroInicio = inicio
            filtroFim = fim
            abrirListaVendas()
        }
    }

    private fun abrirDialogPeriodo(titulo: String, inicioAtual: String?, fimAtual: String?, onAplicar: (String?, String?) -> Unit) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(8), dp(28), dp(8))
        }

        val dataInicio = campo("Data Inicial").apply {
            setText(BrazilianDates.display(inicioAtual ?: ""))
            isFocusable = false
            isClickable = true
            setOnClickListener { abrirCalendario(this) }
        }

        val dataFim = campo("Data Final").apply {
            setText(BrazilianDates.display(fimAtual ?: ""))
            isFocusable = false
            isClickable = true
            setOnClickListener { abrirCalendario(this) }
        }

        layout.addView(campoRotulado("Data inicial:", dataInicio))
        layout.addView(campoRotulado("Data final:", dataFim))

        MaterialAlertDialogBuilder(this)
            .setTitle(titulo)
            .setView(layout)
            .setPositiveButton("Aplicar") { _, _ ->
                onAplicar(
                    BrazilianDates.storage(dataInicio.text.toString()).takeIf { it.isNotBlank() },
                    BrazilianDates.storage(dataFim.text.toString()).takeIf { it.isNotBlank() }
                )
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun adicionarCardVenda(venda: VendaRelatorio) {
        val nome = venda.nome_cliente?.takeIf { it.isNotBlank() } ?: "Cliente Não Informado"
        val quitado = venda.total_pago >= venda.valor_total
        val vencido = estaVencida(venda)

        val corCard = when {
            quitado -> corQuitado
            vencido -> corVencido
            else -> corSuperficie
        }

        val parcelaInfo = if ((venda.parcelas ?: 1) > 1) {
            "Parcela ${venda.parcela_atual ?: 1}/${venda.parcelas ?: 1}"
        } else {
            "À Vista"
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = fundoArredondadoComBorda(corCard, 20f, corBorda)
            isClickable = true
            setOnClickListener { abrirOpcoesCard(venda) }
        }

        card.addView(SaleCardHeader(this, texto(nome, 15f, true), etiquetaStatus(venda)))
        card.addView(texto(parcelaInfo, 12f, false).apply { setTextColor(corTextoSecundario) })
        card.addView(texto("Compra: ${BrazilianDates.display(venda.data_venda ?: "-")} | " +
            "Vencimento: ${BrazilianDates.display(venda.data_vencimento ?: "-")}", 12f, false).apply {
            setTextColor(corTextoSecundario)
        })
        card.addView(ClientReportValues(this, FinancialChartPercentage.money(venda.valor_total), FinancialChartPercentage.money(venda.total_pago),
            FinancialChartPercentage.money(venda.saldo), corTexto, corTextoSecundario, "Valor", "Pago"))
        if (venda.total_pago > 0L) {
            card.addView(texto("Data Pagamento: ${dataPagamentoLocal(venda)}", 12f, false).apply {
                setTextColor(corTextoSecundario)
            })
        }
        adicionarFotoNoCard(card, venda)

        content.addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, dp(4), 0, dp(4)) })
    }

    private fun adicionarFotoNoCard(card: LinearLayout, venda: VendaRelatorio) {
        val bytes = localDb.getPrimeiraFotoVenda(venda.id_venda_pai) ?: return
        val miniatura = decodificarMiniatura(bytes) ?: return
        val linhaFoto = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        linhaFoto.addView(ImageView(this).apply {
            setImageBitmap(miniatura)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Foto do produto; toque para ver todas as fotos da venda"
            setOnClickListener { abrirDetalhesVenda(venda) }
        }, LinearLayout.LayoutParams(dp(80), dp(80)).apply {
            setMargins(0, dp(4), 0, dp(4))
        })
        linhaFoto.addView(botaoVoltar("Ver fotos") { abrirDetalhesVenda(venda) }.apply {
            contentDescription = "Ver todas as fotos da venda"
            minWidth = 0
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(dp(12), 0, 0, 0)
        })
        card.addView(linhaFoto)
    }

    private fun estaVencida(venda: VendaRelatorio): Boolean {
        val vencimento = venda.data_vencimento ?: return false
        val quitado = venda.total_pago >= venda.valor_total
        return !quitado && vencimento < hoje
    }

    private fun etiquetaStatus(venda: VendaRelatorio): TextView {
        val quitado = venda.total_pago >= venda.valor_total
        val vencido = estaVencida(venda)
        return TextView(this).apply {
            text = when {
                quitado -> "QUITADO"
                vencido -> "VENCIDO"
                venda.total_pago > 0L -> "PAGO PARCIALMENTE"
                else -> "EM ABERTO"
            }
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(
                when {
                    quitado -> corStatusQuitadoTexto
                    vencido -> corStatusVencidoTexto
                    venda.total_pago > 0L -> corStatusParcialTexto
                    else -> corStatusAbertoTexto
                }
            )
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(4), dp(10), dp(4))
            background = fundoArredondado(
                when {
                    quitado -> corQuitado
                    vencido -> corVencido
                    venda.total_pago > 0L -> corStatusParcialFundo
                    else -> corStatusAbertoFundo
                },
                18f
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(7), 0, dp(2)) }
        }
    }

    private fun abrirOpcoesCard(venda: VendaRelatorio) {
        lateinit var dialog: AlertDialog
        val opcoes = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }

        fun adicionarOpcao(texto: String, destrutiva: Boolean = false, acao: () -> Unit) {
            opcoes.addView(botaoOpcaoMenu(texto, destrutiva) {
                dialog.dismiss()
                acao()
            })
        }

        adicionarOpcao("Ver detalhes") { abrirDetalhesVenda(venda) }
        adicionarOpcao("Exportar PDF do card") { gerarPdfCard(venda) }
        adicionarOpcao("Editar card") { abrirDialogVenda(venda) }
        adicionarOpcao("Registrar pagamento") { abrirDialogPagamento(venda) }
        adicionarOpcao("Cobrar via WhatsApp") { cobrarViaWhatsApp(venda) }
        adicionarOpcao("Corrigir valor pago") { abrirDialogCorrigirPagamento(venda) }
        adicionarOpcao("Deletar card", destrutiva = true) { confirmarDeletarCard(venda) }

        dialog = MaterialAlertDialogBuilder(this)
            .setTitle(venda.nome_cliente ?: "Venda")
            .setView(opcoes)
            .setNegativeButton("Fechar", null)
            .create()
        dialog.show()
    }

    private fun abrirDetalhesVenda(venda: VendaRelatorio) {
        val cabecalhoCompacto = resources.configuration.fontScale > 1.3f || resources.configuration.screenHeightDp < 400
        val painel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(4))
            background = fundoArredondadoComBorda(corSuperficie, 22f, corBorda)
        }

        if (cabecalhoCompacto) painel.addView(etiquetaStatus(venda))
        painel.addView(linhaDetalhe("Cliente", venda.nome_cliente ?: "Cliente não informado"))
        painel.addView(linhaResponsiva(linhaDetalhe("Valor da venda", moeda.format(venda.valor_total), true), linhaDetalhe("Valor pago", moeda.format(venda.total_pago), true)))
        painel.addView(linhaDetalhe("Saldo faltante", moeda.format(venda.saldo), true))
        painel.addView(linhaDetalhe("Descrição", venda.descricao ?: "-"))
        painel.addView(linhaResponsiva(linhaDetalhe("Data da compra", BrazilianDates.display(venda.data_venda ?: "-")), linhaDetalhe("Vencimento", BrazilianDates.display(venda.data_vencimento ?: "-"))))
        painel.addView(linhaDetalhe("Parcela", "${venda.parcela_atual ?: 1}/${venda.parcelas ?: 1}"))

        val fotos = localDb.getFotosVenda(venda.id_venda_pai)
        if (fotos.isNotEmpty()) {
            painel.addView(texto("Fotos do produto (${fotos.size}) — toque para ampliar:", 14f, true))
            if (fotos.size > 1) {
                painel.addView(texto("Deslize para os lados para ver todas as fotos.", 13f, false))
            }
            val faixa = HorizontalScrollView(this)
            val miniaturas = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            fotos.forEachIndexed { indice, bytes ->
                miniaturas.addView(ImageView(this).apply {
                    setImageBitmap(decodificarMiniatura(bytes))
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    contentDescription = "Foto ${indice + 1} de ${fotos.size}; toque para ampliar"
                    setOnClickListener { mostrarFoto(bytes) }
                }, LinearLayout.LayoutParams(dp(96), dp(96)).apply { setMargins(0, dp(6), dp(8), dp(6)) })
            }
            faixa.addView(miniaturas)
            painel.addView(faixa)
        }

        if (venda.total_pago > 0L) {
            painel.addView(linhaDetalhe("Data do pagamento", dataPagamentoLocal(venda)))
        }

        val estrutura = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val cabecalho = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(4))
            addView(texto("Detalhes da Venda", if (cabecalhoCompacto && resources.configuration.screenWidthDp < 360) 16f else 20f, true).apply { setTextColor(corPrimariaEscura) })
            if (!cabecalhoCompacto) addView(etiquetaStatus(venda))
        }
        estrutura.addView(cabecalho)
        estrutura.addView(ScrollView(this).apply { addView(painel) }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        lateinit var dialog: AlertDialog
        // O formulário existente aceita apenas valor positivo até o saldo.
        val pagamento = if (venda.saldo > 0L) botaoVoltar("Registrar Pagamento") { dialog.dismiss(); abrirDialogPagamento(venda) } else null
        val pdf = botaoVoltar("PDF do Card") { dialog.dismiss(); gerarPdfCard(venda) }
        val fechar = botaoVoltar("Fechar") { dialog.dismiss() }
        val rodape = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(4), dp(12), dp(8))
            background = fundoArredondadoComBorda(corSuperficie, 16f, corBorda)
            if (pagamento != null) addView(pagamento, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(pdf, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                addView(fechar, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = dp(8) })
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { if (pagamento != null) topMargin = dp(4) })
        }
        estrutura.addView(rodape)
        dialog = MaterialAlertDialogBuilder(this).setView(estrutura).create()
        dialog.show()
        dialog.window?.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, minOf(dp(680), (dp(resources.configuration.screenHeightDp) * 0.9).toInt()))
    }

    private fun linhaResponsiva(vararg elementos: View, larguraMinima: Int = 360): LinearLayout = LinearLayout(this).apply {
        val horizontal = resources.configuration.screenWidthDp >= larguraMinima &&
            (resources.configuration.fontScale <= 1.3f || (resources.configuration.screenHeightDp < 400 && resources.configuration.screenWidthDp >= 600))
        orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        elementos.forEachIndexed { indice, elemento ->
            addView(elemento, LinearLayout.LayoutParams(
                if (horizontal) 0 else LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                if (horizontal) 1f else 0f
            ).apply {
                if (indice > 0) { if (horizontal) leftMargin = dp(8) else topMargin = dp(4) }
            })
        }
    }

    private fun botaoFiltro(rotulo: String, ativo: Boolean, acao: () -> Unit): Button = botaoVoltar(rotulo, acao).apply {
        minWidth = dp(48)
        minHeight = dp(48)
        setPadding(dp(10), dp(6), dp(10), dp(6))
        gravity = Gravity.CENTER
        isSingleLine = false
        maxLines = 2
        val textColors = ContextCompat.getColorStateList(
            this@MainActivity,
            if (ativo) R.color.primary_button_text else R.color.secondary_button_text
        )
        setTextColor(textColors)
        backgroundTintList = ContextCompat.getColorStateList(
            this@MainActivity,
            if (ativo) R.color.primary_button_background else R.color.secondary_button_background
        )
        background = if (ativo) fundoArredondado(corPrimaria, 18f) else fundoArredondadoComBorda(corSuperficie, 18f, corBorda)
        isSelected = ativo
        contentDescription = "$rotulo: filtro ${if (ativo) "ativo" else "inativo"}"
    }

    private fun Button.prepararBotaoFoto() {
        minWidth = 0
        minHeight = dp(50)
        setPadding(dp(8), dp(8), dp(8), dp(8))
        gravity = Gravity.CENTER
        isSingleLine = false
        maxLines = 2
        ellipsize = null
    }

    private fun criarBotoesFoto(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        addView(botaoVoltar("Galeria") {
            selecionarFotos.launch("image/*")
        }.apply { prepararBotaoFoto() }, LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ))
        addView(botaoVoltar("Abrir câmera") {
            try {
                val arquivo = File.createTempFile("produto_", ".jpg", cacheDir)
                arquivoCamera = arquivo
                val uri = FileProvider.getUriForFile(this@MainActivity, "${packageName}.provider", arquivo)
                fotografarProduto.launch(uri)
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Não foi possível abrir a câmera: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }.apply { prepararBotaoFoto() }, LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ).apply { leftMargin = dp(8) })
    }

    private fun linhaDetalhe(rotulo: String, valor: String, destaque: Boolean = false): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(3), 0, dp(3))

            addView(texto("$rotulo:", 12f, true).apply {
                setTextColor(corTextoSecundario)
            })
            addView(texto(valor, if (destaque) 17f else 15f, destaque).apply {
                setTextColor(if (destaque) corPrimariaEscura else corTexto)
            })

            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                setStroke(0, Color.TRANSPARENT)
            }
        }

    private fun painelMensagem(mensagem: String, aviso: Boolean = false): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(14))
            background = fundoArredondadoComBorda(
                if (aviso) corErroFundo else corSuperficie,
                20f,
                if (aviso) corErroContorno else corBorda
            )
            addView(texto(mensagem, 14f, false).apply {
                setTextColor(if (aviso) corErroTexto else corTexto)
                setLineSpacing(0f, 1.15f)
            })
        }

    
private fun abrirDashboardFinanceiro() {
        telaAtual = "dashboard"
        content.removeAllViews()
        val mesSelecionado = mesDashboardSelecionado ?: financialReportPreferences.selectedMonth() ?: mesAtual
        mesDashboardSelecionado = mesSelecionado
        val vendasDashboard = vendasCache.filter { (it.data_venda ?: "").startsWith(mesSelecionado) }
        statusText.text = "Financeiro"

        configurarRetorno { abrirMenuPrincipal() }
        content.addView(linhaResponsiva(
            texto("Competência", 14f, true).apply { gravity = Gravity.CENTER_VERTICAL; minHeight = dp(48) },
            botaoRelatorio("$mesSelecionado ▾") { abrirSelecionarMesDashboard() }.apply {
                contentDescription = "Selecionar mês do financeiro: $mesSelecionado"
            }
        ), margemCardResumo())

        val totalVendido = FinancialProjection.soldInMonth(vendasCache, mesSelecionado)
        val parcelasVencendo = FinancialProjection.due(vendasCache, mesSelecionado)
        val totalVencimentos = parcelasVencendo.sumOf { it.valor_total }
        val totalPendenteVencimentos = FinancialProjection.outstanding(vendasCache, mesSelecionado)
        val totalPendenteGlobal = FinancialProjection.totalOutstanding(vendasCache)

        content.addView(criarCardResumo(
            "Vendido no mês", moeda.format(totalVendido), "Soma das parcelas pela data da venda."
        ) { abrirDetalhamentoFinanceiro("dashboard", "vendido") }, margemCardResumo())
        content.addView(criarCardResumo(
            "A receber no mês", moeda.format(totalPendenteVencimentos), "Parcelas com vencimento nesta competência, menos pagamentos."
        ) { abrirDetalhamentoFinanceiro("dashboard", "a_receber_mes") }, margemCardResumo())
        content.addView(criarCardResumo(
            "Total a receber de clientes", moeda.format(totalPendenteGlobal), "Saldo pendente de todas as competências."
        ) { abrirDetalhamentoFinanceiro("dashboard", "total_a_receber") }, margemCardResumo())

        val detalhes = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            tag = "financial-dashboard-details"
        }
        val expansor = botaoRelatorio("Detalhamento financeiro ▸") {}
        expansor.tag = "financial-dashboard-details-toggle"
        expansor.contentDescription = "Expandir detalhamento financeiro"
        expansor.setOnClickListener {
            val expandir = detalhes.visibility != View.VISIBLE
            detalhes.visibility = if (expandir) View.VISIBLE else View.GONE
            expansor.text = "Detalhamento financeiro ${if (expandir) "▾" else "▸"}"
            expansor.contentDescription = if (expandir) "Recolher detalhamento financeiro" else "Expandir detalhamento financeiro"
            expansor.isSelected = expandir
        }
        content.addView(expansor, margemCardResumo())
        content.addView(detalhes, margemCardResumo())

        fun adicionarIndicadorDetalhado(titulo: String, valor: String, acao: (() -> Unit)? = null) {
            detalhes.addView(criarCardResumo(titulo, valor, acao = acao), margemCardResumo())
        }

        val totalRecebido = vendasDashboard.sumOf { it.total_pago }
        val totalSaldoVendas = vendasDashboard.sumOf { it.saldo }
        val clientesDebito = vendasDashboard
            .filter { it.saldo > 0L }
            .mapNotNull { it.nome_cliente }
            .distinct()
            .size
        val vendasVencidas = vendasDashboard.count { estaVencida(it) }

        detalhes.addView(texto("Indicadores financeiros", 17f, true), margemCardResumo())
        adicionarIndicadorDetalhado("Total vendido pelas vendas do mês", moeda.format(totalVendido)) {
            abrirDetalhamentoFinanceiro("dashboard", "vendido")
        }
        adicionarIndicadorDetalhado("Pago acumulado dessas vendas", moeda.format(totalRecebido)) {
            abrirDetalhamentoFinanceiro("dashboard", "recebido")
        }
        adicionarIndicadorDetalhado("Saldo atual dessas vendas", moeda.format(totalSaldoVendas)) {
            abrirDetalhamentoFinanceiro("dashboard", "faltante")
        }
        adicionarIndicadorDetalhado("Clientes com saldo", clientesDebito.toString()) {
            abrirDetalhamentoFinanceiro("dashboard", "clientes_debito")
        }
        adicionarIndicadorDetalhado("Vendas vencidas", vendasVencidas.toString()) {
            abrirDetalhamentoFinanceiro("dashboard", "vencidos")
        }
        adicionarIndicadorDetalhado("Vendas registradas no mês", vendasDashboard.size.toString()) {
            abrirDetalhamentoFinanceiro("dashboard", "todos")
        }
        adicionarIndicadorDetalhado("Parcelas com vencimento no mês", moeda.format(totalVencimentos)) {
            abrirDetalhamentoFinanceiro("dashboard", "vencimentos")
        }

        val pagamentosDoMes = vendasCache.flatMap { venda ->
            venda.pagamentos.filter { it.data_pagamento?.startsWith("$mesSelecionado-") == true }
                .map { venda to it }
        }.sortedBy { it.second.data_pagamento.orEmpty() }
        val totalPagamentosDoMes = FinancialProjection.receivedByPaymentDate(vendasCache, mesSelecionado)
        adicionarIndicadorDetalhado("Pagamentos recebidos no mês", moeda.format(totalPagamentosDoMes))
        detalhes.addView(texto("Pagamentos registrados por data de recebimento", 15f, true), margemCardResumo())
        if (pagamentosDoMes.isEmpty()) {
            detalhes.addView(texto("Nenhum pagamento registrado nesta competência.", 14f, false), margemCard())
        } else {
            pagamentosDoMes.forEach { (venda, pagamento) ->
                val identificador = "${venda.id_venda_pai ?: venda.id_venda.toLong()} / ${venda.parcela_atual ?: 1}"
                detalhes.addView(texto(
                    "${BrazilianDates.display(pagamento.data_pagamento.orEmpty())} · ${venda.nome_cliente.orEmpty()} · $identificador · ${moeda.format(pagamento.valor_pago)}",
                    14f,
                    false
                ).apply { setPadding(dp(12), dp(8), dp(12), dp(8)) }, margemCard())
            }
        }

        detalhes.addView(texto("Projeção por vencimento em $mesSelecionado", 17f, true), margemCardResumo())
        detalhes.addView(texto(
            "O valor considera as parcelas que vencem no mês e desconta pagamentos parciais ou quitações.", 14f, false
        ), margemCard())
        adicionarIndicadorDetalhado("Valor original das parcelas", moeda.format(totalVencimentos)) {
            abrirDetalhamentoFinanceiro("dashboard", "vencimentos")
        }
        adicionarIndicadorDetalhado("Saldo pendente das parcelas", moeda.format(totalPendenteVencimentos)) {
            abrirDetalhamentoFinanceiro("dashboard", "a_receber_mes")
        }
        adicionarGraficoDashboard(totalVendido, totalRecebido, totalSaldoVendas, totalVencimentos, totalPendenteVencimentos, detalhes)

        detalhes.addView(texto("Relatórios e exportações", 17f, true), margemCardResumo())
        detalhes.addView(botaoRelatorio("Relatório mensal") { abrirResumoMes() }, margemCardResumo())
        detalhes.addView(botaoRelatorio("Relatório por período") { abrirFiltroResumoPeriodo() }, margemCardResumo())
        detalhes.addView(botaoRelatorio("Gerar PDF financeiro") {
            gerarPdfResumo(vendasDashboard, "resumo_vendas_simples_${mesSelecionado}.pdf", mesSelecionado)
        }, margemCardResumo())
        detalhes.addView(botaoRelatorio("Exportar CSV tradicional") {
            exportarCsvResumo(vendasDashboard, "resumo_${mesSelecionado}.csv")
        }, margemCardResumo())
        detalhes.addView(botaoRelatorio("Exportar previsão CSV") {
            val month = mesDashboardSelecionado ?: financialReportPreferences.selectedMonth() ?: mesAtual
            criarArquivoProjecaoCsv.launch("previsao_financeira_$month.csv")
        }, margemCardResumo())
    }

    private fun abrirDetalhamentoFinanceiro(origem: String, metrica: String) {
        origemDetalheFinanceiro = origem
        metricaDetalheFinanceiro = metrica
        telaAtual = "financeiro_detalhe"
        content.removeAllViews()

        val base = when {
            metrica == "total_a_receber" -> vendasCache
            else -> when (metrica) {
                "vencimentos", "a_receber_mes" -> FinancialProjection.due(
                    vendasCache, if (origem == "mensal") mesResumoSelecionado ?: mesAtual else mesDashboardSelecionado ?: mesAtual
                )
                else -> when (origem) {
                    "dashboard" -> vendasCache.filter {
                        (it.data_venda ?: "").startsWith(mesDashboardSelecionado ?: mesAtual)
                    }
                    "mensal" -> vendasCache.filter {
                        (it.data_venda ?: "").startsWith(mesResumoSelecionado ?: mesAtual)
                    }
                    "periodo" -> vendasCache.filter { venda ->
                        val data = venda.data_venda ?: ""
                        (relatorioInicio?.let { data >= it } ?: true) &&
                            (relatorioFim?.let { data <= it } ?: true)
                    }
                    else -> vendasCache
                }
            }
        }

        val lista = base.filter { venda ->
            when (metrica) {
                "recebido" -> venda.total_pago > 0L
                "faltante", "abertos", "clientes_debito" -> venda.saldo > 0L
                "vencidos" -> estaVencida(venda)
                "quitados" -> venda.total_pago >= venda.valor_total && venda.valor_total > 0L
                "vencimentos" -> true
                "a_receber_mes" -> venda.saldo > 0L
                "total_a_receber" -> venda.saldo > 0L
                else -> true
            }
        }.sortedByDescending { it.data_vencimento ?: "" }

        val titulo = when (metrica) {
            "vendido" -> "Total vendido"
            "recebido" -> "Total recebido"
            "faltante" -> if (origem == "dashboard" || origem == "mensal") "Saldo atual das vendas" else "Saldo a receber"
            "abertos" -> "Cards em aberto"
            "vencidos" -> "Cards vencidos"
            "quitados" -> "Cards quitados"
            "clientes_debito" -> "Clientes"
            "vencimentos" -> "Parcelas com vencimento no mês"
            "a_receber_mes" -> "A receber no mês"
            "total_a_receber" -> "Total a receber de clientes"
            else -> "Todos os cards"
        }
        val periodo = when {
            metrica == "total_a_receber" -> "Todos os vencimentos"
            origem == "dashboard" -> mesDashboardSelecionado ?: mesAtual
            origem == "mensal" -> mesResumoSelecionado ?: mesAtual
            origem == "periodo" -> "${BrazilianDates.display(relatorioInicio ?: "...")} até ${BrazilianDates.display(relatorioFim ?: "...")}"
            else -> "Todos os períodos"
        }
        val total = when (metrica) {
            "vendido" -> moeda.format(lista.sumOf { it.valor_total })
            "recebido" -> moeda.format(lista.sumOf { it.total_pago })
            "faltante" -> moeda.format(lista.sumOf { it.saldo })
            "vencimentos" -> moeda.format(lista.sumOf { it.valor_total })
            "a_receber_mes" -> moeda.format(lista.sumOf { it.saldo.coerceAtLeast(0L) })
            "total_a_receber" -> moeda.format(FinancialProjection.totalOutstanding(lista))
            "clientes_debito" -> lista.mapNotNull { it.nome_cliente }.distinct().size.toString()
            else -> lista.size.toString()
        }
        statusText.text = "$titulo | $periodo"
        configurarRetorno { voltarDetalhamentoFinanceiro() }
        adicionarCardResumo(titulo, total)
        content.addView(texto("$periodo • ${lista.size} cards", 14f, false), margemCard())
        if (lista.isEmpty()) {
            content.addView(texto("Nenhum card encontrado.", 16f, false))
        } else {
            lista.forEach { adicionarCardVenda(it) }
        }
    }

    private fun voltarDetalhamentoFinanceiro() {
        when (origemDetalheFinanceiro) {
            "mensal" -> abrirResumoMes()
            "periodo" -> abrirResumoPeriodo()
            else -> abrirDashboardFinanceiro()
        }
    }

    private fun abrirSelecionarMesDashboard() {
        val mesesDisponiveis = FinancialProjection.availableMonths(vendasCache, mesAtual)

        MaterialAlertDialogBuilder(this)
            .setTitle("Mês Do Financeiro")
            .setItems(mesesDisponiveis.toTypedArray()) { _, which ->
                selecionarMesFinanceiro(mesesDisponiveis[which])
                abrirDashboardFinanceiro()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun botaoRelatorio(rotulo: String, acao: () -> Unit): Button = botaoVoltar(rotulo, acao).apply {
        minHeight = dp(48)
        minWidth = dp(48)
        setPadding(dp(10), dp(6), dp(10), dp(6))
    }

    // Values stay complete: choose one column when the measured text needs more space.
    private fun linhaIndicadores(vararg indicadores: LinearLayout): LinearLayout {
        val larguraTexto = indicadores.maxOfOrNull { indicador ->
            (0 until indicador.childCount).mapNotNull { indicador.getChildAt(it) as? TextView }
                .maxOfOrNull { android.text.Layout.getDesiredWidth(it.text, it.paint) } ?: 0f
        } ?: 0f
        val larguraMinima = maxOf(360, kotlin.math.ceil(larguraTexto / resources.displayMetrics.density * 2 + 96).toInt())
        return linhaResponsiva(*indicadores, larguraMinima = larguraMinima).apply {
            setPadding(0, dp(3), 0, dp(3))
        }
    }

    private fun cardDashboard(
        titulo: String, valor: String, peso: Float, acao: (() -> Unit)? = null
    ): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(8), dp(10), dp(8))
            minimumHeight = dp(64)
            background = fundoArredondadoComBorda(corSuperficie, 24f, corBorda)
        }

        card.addView(texto(titulo, 12f, false).apply {
            gravity = Gravity.CENTER
            setTextColor(corTextoSecundario)
        })

        card.addView(texto(valor, 16f, true).apply {
            gravity = Gravity.CENTER
        })

        val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, peso)
        card.layoutParams = params
        if (acao != null) {
            card.isClickable = true
            card.isFocusable = true
            card.setOnClickListener { acao() }
        }
        return card
    }



    private fun abrirFiltroResumoPeriodo() {
        abrirDialogPeriodo("Relatório Por Período", relatorioInicio, relatorioFim) { inicio, fim ->
            relatorioInicio = inicio
            relatorioFim = fim
            abrirResumoPeriodo()
        }
    }

    private fun abrirResumoPeriodo() {
        telaAtual = "resumo_periodo"
        content.removeAllViews()
        statusText.text = "Resumo Por Período"

        configurarRetorno { abrirDashboardFinanceiro() }
        content.addView(botaoVoltar("Alterar Período") { abrirFiltroResumoPeriodo() })

        val lista = vendasCache.filter { venda ->
            val data = venda.data_venda ?: ""
            val okInicio = relatorioInicio?.let { data >= it } ?: true
            val okFim = relatorioFim?.let { data <= it } ?: true
            okInicio && okFim
        }

        content.addView(botaoVoltar("Enviar Imagem Pelo WhatsApp") {
            compartilharResumoPeriodoWhatsApp(lista)
        })

        content.addView(texto("Período: ${BrazilianDates.display(relatorioInicio ?: "...")} até ${BrazilianDates.display(relatorioFim ?: "...")}", 15f, true))
        adicionarCardResumo("Quantidade De Cards", lista.size.toString()) {
            abrirDetalhamentoFinanceiro("periodo", "todos")
        }
        adicionarCardResumo("Cards Vencidos", lista.count { estaVencida(it) }.toString()) {
            abrirDetalhamentoFinanceiro("periodo", "vencidos")
        }
        adicionarCardResumo("Total Vendido", moeda.format(lista.sumOf { it.valor_total })) {
            abrirDetalhamentoFinanceiro("periodo", "vendido")
        }
        adicionarCardResumo("Total Recebido", moeda.format(lista.sumOf { it.total_pago })) {
            abrirDetalhamentoFinanceiro("periodo", "recebido")
        }
        adicionarCardResumo("Saldo Faltante", moeda.format(lista.sumOf { it.saldo })) {
            abrirDetalhamentoFinanceiro("periodo", "faltante")
        }
    }

    
private fun abrirResumoMes() {
        telaAtual = "resumo_mes"
        content.removeAllViews()
        statusText.text = "Relatório Mensal"

        configurarRetorno { abrirDashboardFinanceiro() }

        val mesSelecionado = mesResumoSelecionado ?: financialReportPreferences.selectedMonth() ?: mesAtual
        mesResumoSelecionado = mesSelecionado
        val vendasMes = vendasCache.filter { (it.data_venda ?: "").startsWith(mesSelecionado) }
        val vencimentosMes = FinancialProjection.due(vendasCache, mesSelecionado)

        content.addView(botaoVoltar("Selecionar Outro Mês") { abrirSelecionarMesResumo() })

        adicionarCardResumo("Mês Selecionado", mesSelecionado)
        adicionarCardResumo("Quantidade De Cards", vendasMes.size.toString()) {
            abrirDetalhamentoFinanceiro("mensal", "todos")
        }
        adicionarCardResumo("Cards Em Aberto", vendasMes.count { it.saldo > 0L }.toString()) {
            abrirDetalhamentoFinanceiro("mensal", "abertos")
        }
        adicionarCardResumo("Cards Vencidos", vendasMes.count { estaVencida(it) }.toString()) {
            abrirDetalhamentoFinanceiro("mensal", "vencidos")
        }
        adicionarCardResumo("Cards Quitados", vendasMes.count { it.total_pago >= it.valor_total && it.valor_total > 0L }.toString()) {
            abrirDetalhamentoFinanceiro("mensal", "quitados")
        }
        adicionarCardResumo("Total Vendido No Mês", moeda.format(vendasMes.sumOf { it.valor_total })) {
            abrirDetalhamentoFinanceiro("mensal", "vendido")
        }
        adicionarCardResumo("Pago acumulado das vendas do mês", moeda.format(vendasMes.sumOf { it.total_pago })) {
            abrirDetalhamentoFinanceiro("mensal", "recebido")
        }
        adicionarCardResumo("Saldo atual das vendas do mês", moeda.format(vendasMes.sumOf { it.saldo })) {
            abrirDetalhamentoFinanceiro("mensal", "faltante")
        }
        adicionarCardResumo("Parcelas com vencimento no mês", moeda.format(vencimentosMes.sumOf { it.valor_total })) {
            abrirDetalhamentoFinanceiro("mensal", "vencimentos")
        }
        adicionarCardResumo("A receber no mês", moeda.format(vencimentosMes.sumOf { it.saldo.coerceAtLeast(0L) })) {
            abrirDetalhamentoFinanceiro("mensal", "a_receber_mes")
        }
        adicionarCardResumo("Pagamentos registrados no mês", moeda.format(FinancialProjection.receivedByPaymentDate(vendasCache, mesSelecionado)))

        content.addView(botaoVoltar("Gerar PDF Deste Mês") {
            gerarPdfResumo(vendasMes, "resumo_${mesSelecionado}.pdf", mesSelecionado)
        })
        content.addView(botaoVoltar("Exportar CSV Deste Mês") {
            exportarCsvResumo(vendasMes, "resumo_${mesSelecionado}.csv")
        })
    }

    private fun abrirSelecionarMesResumo() {
        val mesesDisponiveis = FinancialProjection.availableMonths(vendasCache, mesAtual)

        MaterialAlertDialogBuilder(this)
            .setTitle("Selecionar Mês")
            .setItems(mesesDisponiveis.toTypedArray()) { _, which ->
                selecionarMesFinanceiro(mesesDisponiveis[which])
                abrirResumoMes()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }


    private fun abrirResumoClientes() {
        telaAtual = "resumo_clientes"
        content.removeAllViews()
        statusText.text = "Relatório Por Cliente"

        configurarRetorno { abrirMenuPrincipal() }

        val pesquisaCliente = campo("Pesquisar Cliente").apply {
            setText(filtroClienteResumo)
            setSingleLine(true)
            setOnEditorActionListener { _, _, _ ->
                filtroClienteResumo = text.toString()
                abrirResumoClientes()
                true
            }
        }
        pesquisaCliente.minHeight = dp(48)
        pesquisaCliente.contentDescription = "Pesquisar cliente"
        val aplicarCliente = botaoRelatorio("Aplicar") {
            filtroClienteResumo = pesquisaCliente.text.toString()
            abrirResumoClientes()
        }
        content.addView(linhaResponsiva(pesquisaCliente, aplicarCliente), margemCardResumo())

        if (filtroClienteResumo.isNotBlank()) {
            content.addView(botaoRelatorio("Limpar Pesquisa") {
                filtroClienteResumo = ""
                abrirResumoClientes()
            })
        }

        val agrupado = vendasCache
            .filter {
                filtroClienteResumo.isBlank() ||
                        (it.nome_cliente ?: "").contains(filtroClienteResumo, ignoreCase = true)
            }
            .groupBy {
                it.nome_cliente?.takeIf { nome -> nome.isNotBlank() } ?: "Cliente Não Informado"
            }
            .toSortedMap()

        if (agrupado.isEmpty()) {
            content.addView(texto("Nenhum Cliente Encontrado.", 16f, false))
            return
        }

        agrupado.forEach { (cliente, vendas) ->
            val vendido = vendas.sumOf { it.valor_total }
            val recebido = vendas.sumOf { it.total_pago }
            val faltante = vendas.sumOf { it.saldo }
            val temVencida = vendas.any { estaVencida(it) }
            val tudoQuitado = vendas.all { it.total_pago >= it.valor_total }
            val cor = when {
                temVencida -> corVencido
                tudoQuitado -> corQuitado
                else -> corSuperficie
            }

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(8), dp(10), dp(8))
                minimumHeight = dp(48)
                background = fundoArredondadoComBorda(cor, 26f, corBorda)
                isClickable = true
                isFocusable = true
                setOnClickListener { abrirHistoricoCliente(cliente, vendas) }
            }

            val quantidade = if (vendas.size == 1) "1 venda" else "${vendas.size} vendas"
            card.addView(texto("$cliente — $quantidade", 15f, false))
            card.addView(ClientReportValues(this,
                moeda.format(vendido), moeda.format(recebido), moeda.format(faltante),
                corTexto, corTextoSecundario
            ))
            content.addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(4), 0, dp(4)) })
        }
    }

    

private fun abrirHistoricoCliente(cliente: String, vendas: List<VendaRelatorio>) {
        telaAtual = "resumo_clientes"
        content.removeAllViews()
        statusText.text = "Histórico Do Cliente"

        configurarRetorno { abrirResumoClientes() }

        val totalVendido = vendas.sumOf { it.valor_total }
        val totalRecebido = vendas.sumOf { it.total_pago }
        val totalFaltante = vendas.sumOf { it.saldo }

        val resumo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(18))
            background = fundoArredondadoComBorda(corSuperficie, 24f, corBorda)
        }

        resumo.addView(texto(cliente, 20f, true))
        resumo.addView(texto("Total Vendido: ${moeda.format(totalVendido)}", 15f, false))
        resumo.addView(texto("Total Recebido: ${moeda.format(totalRecebido)}", 15f, false))
        resumo.addView(texto("Faltante: ${moeda.format(totalFaltante)}", 16f, true))
        content.addView(resumo, margemCard())

        content.addView(botaoVoltar("Gerar Extrato PDF") {
            gerarPdfCliente(cliente, vendas)
        })

        vendas.sortedWith(compareBy<VendaRelatorio> { it.data_venda ?: "" }.thenBy { it.data_vencimento ?: "" })
            .forEach { venda ->
                adicionarCardHistoricoCliente(venda)
            }
    }

    private fun adicionarCardHistoricoCliente(venda: VendaRelatorio) {
        val quitado = venda.total_pago >= venda.valor_total
        val vencido = estaVencida(venda)

        val corCard = when {
            quitado -> corQuitado
            vencido -> corVencido
            else -> corSuperficie
        }

        val parcelaInfo = if ((venda.parcelas ?: 1) > 1) {
            "Parcela ${venda.parcela_atual ?: 1}/${venda.parcelas ?: 1}"
        } else {
            "À Vista"
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(18))
            background = fundoArredondadoComBorda(corCard, 24f, corBorda)
            isClickable = true
            setOnClickListener { abrirDetalhesVenda(venda) }
        }

        val descricao = venda.descricao?.takeIf { it.isNotBlank() } ?: "Venda"
        val compra = BrazilianDates.display(venda.data_venda ?: "-")
        val vencimento = BrazilianDates.display(venda.data_vencimento ?: "-")

        card.addView(texto(descricao, 18f, true))
        card.addView(etiquetaStatus(venda))
        adicionarFotoNoCard(card, venda)

        val detalhes = TextView(this).apply {
            text = parcelaInfo +
                    "\nCompra: " + compra +
                    "\nVencimento: " + vencimento +
                    "\nValor: " + moeda.format(venda.valor_total) +
                    "\nPago: " + moeda.format(venda.total_pago) +
                    "\nFaltante: " + moeda.format(venda.saldo)
            textSize = 15f
            setTextColor(corTextoSecundario)
            setPadding(0, dp(6), 0, 0)
        }

        card.addView(detalhes)
        content.addView(card, margemCard())
    }

    
private fun cobrarViaWhatsApp(venda: VendaRelatorio) {
        val cliente = venda.nome_cliente?.takeIf { it.isNotBlank() } ?: "Cliente"
        val vencimento = BrazilianDates.display(venda.data_vencimento ?: "-")
        val saldo = venda.saldo

        if (saldo <= 0L) {
            Toast.makeText(this, "Venda já está quitada.", Toast.LENGTH_SHORT).show()
            return
        }

        val quantidadeParcelas = (venda.parcelas ?: 1).coerceAtLeast(1)
        val parcelada = quantidadeParcelas > 1
        val detalhesCobranca = if (parcelada) {
            val parcela = venda.parcela_atual?.takeIf { it in 1..quantidadeParcelas }
            val identificacao = parcela?.let { "Parcela em cobrança: $it de $quantidadeParcelas\n" }
                ?: "Parcela em cobrança: número não informado\n"
            "Compra parcelada em $quantidadeParcelas vezes\n" + identificacao +
                "Valor desta parcela: ${moeda.format(venda.valor_total)}\n" +
                "Já pago nesta parcela: ${moeda.format(venda.total_pago)}\n" +
                "Valor em aberto desta parcela: ${moeda.format(saldo)}\n"
        } else {
            "Compra à vista (parcela única)\n" +
                "Valor da compra: ${moeda.format(venda.valor_total)}\n" +
                "Já pago: ${moeda.format(venda.total_pago)}\n" +
                "Valor em aberto: ${moeda.format(saldo)}\n"
        }
        val parcelasDaCompra = if (parcelada && !venda.id_venda_pai.isNullOrBlank()) {
            vendasCache.filter { it.id_venda_pai == venda.id_venda_pai }
        } else emptyList()
        val compraCompleta = parcelasDaCompra.size == quantidadeParcelas &&
            parcelasDaCompra.all { it.parcelas == quantidadeParcelas } &&
            parcelasDaCompra.mapNotNull { it.parcela_atual }.toSet() == (1..quantidadeParcelas).toSet()
        val resumoCompra = if (parcelada && compraCompleta) {
            "\nTotal da compra: ${moeda.format(parcelasDaCompra.sumOf { it.valor_total })}\n" +
                "Já pago no total da compra: ${moeda.format(parcelasDaCompra.sumOf { it.total_pago })}\n"
        } else ""

        val mensagem = "Olá, $cliente.\n\n" +
                "Identificamos um valor pendente referente à sua compra.\n\n" +
                detalhesCobranca + resumoCompra +
                "Vencimento: $vencimento\n\n" +
                "Caso já tenha efetuado o pagamento, por favor desconsidere esta mensagem.\n\n" +
                BusinessIdentity.thanks(businessPreferences.businessName)

        val uri = Uri.parse("https://wa.me/?text=" + Uri.encode(mensagem))
        val intent = Intent(Intent.ACTION_VIEW, uri)
        startActivity(intent)
    }



    private fun adicionarGraficoDashboard(
        totalVendido: Long, totalRecebido: Long, totalReceber: Long,
        totalVencimentos: Long, totalPendenteVencimentos: Long, parent: LinearLayout = content
    ) {
        val maxValor = maxOf(totalVendido, totalRecebido, totalReceber, totalVencimentos, totalPendenteVencimentos, 1L)

        fun barra(label: String, valor: Long, basePercentual: Long = totalVendido): LinearLayout {
            val wrapper = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(5), dp(10), dp(5))
                background = fundoArredondadoComBorda(corSuperficie, 22f, corBorda)
            }

            val valueLabel = "${FinancialChartPercentage.money(valor)} · ${FinancialChartPercentage.format(valor, basePercentual)}"
            wrapper.addView(FinancialChartLabel(this, label, valueLabel, corTexto))

            val fundo = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                background = fundoArredondado(corSuperficieVariante, 12f)
            }

            val largura = ((resources.displayMetrics.widthPixels - dp(80)) * (valor.toDouble() / maxValor.toDouble())).toInt().coerceAtLeast(dp(12))
            val barra = LinearLayout(this).apply {
                background = fundoArredondado(corPrimaria, 12f)
            }

            fundo.addView(barra, LinearLayout.LayoutParams(largura, dp(16)))
            wrapper.addView(fundo, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(16)).apply {
                setMargins(0, dp(6), 0, 0)
            })

            return wrapper
        }

        parent.addView(texto("Gráfico Financeiro", 18f, true).apply {
            setPadding(0, dp(12), 0, dp(4))
        })
        parent.addView(barra("Vendido", totalVendido), margemCardResumo())
        parent.addView(barra("Pago acumulado das vendas", totalRecebido), margemCardResumo())
        parent.addView(barra("Saldo dessas vendas", totalReceber), margemCardResumo())
        parent.addView(barra("Vencimentos do mês", totalVencimentos, totalVencimentos), margemCardResumo())
        parent.addView(barra("A receber no mês", totalPendenteVencimentos, totalVencimentos), margemCardResumo())
    }

    private fun abrirBackupLocal() {
        telaAtual = "backup"
        content.removeAllViews()
        statusText.text = "Dados E Backup"

        configurarRetorno { abrirMenuPrincipal() }
        adicionarCardResumo("Cards No SQLite", vendasCache.size.toString())
        content.addView(botaoVoltar("Exportar CSV Para Excel") {
            exportarCsvResumo(vendasCache, "vendas_simples_sqlite.csv")
        })

        content.addView(botaoVoltar("Fazer Backup Do SQLite") {
            fazerBackupBancoSqlite()
        })

        content.addView(botaoVoltar("Compartilhar Backup SQLite") {
            compartilharBackupSqlite()
        })

        content.addView(texto(
            "Seus dados e fotos ficam neste aparelho. Faça backups regularmente e compartilhe uma cópia para guardá-la em outro local.",
            14f,
            false
        ))
    }

    private fun fazerBackupBancoSqlite(): File? {
        return try {
            val destino = File(filesDir, "backup_vendas_simples_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.db")
            backupManager.createBackup(Uri.fromFile(destino), localDb, entitlementRepository.currentState(localDb.totalVendas())).getOrThrow()
            Toast.makeText(this, "Backup SQLite salvo.", Toast.LENGTH_SHORT).show()
            destino
        } catch (e: Exception) {
            Toast.makeText(this, mensagemFalhaBackup(e), Toast.LENGTH_LONG).show()
            null
        }
    }

    private fun compartilharBackupSqlite() {
        try {
            val file = fazerBackupBancoSqlite() ?: return
            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Compartilhar backup SQLite"))
        } catch (e: Exception) {
            Toast.makeText(this, mensagemFalhaBackup(e), Toast.LENGTH_LONG).show()
        }
    }

    private fun exportarCsvResumo(lista: List<VendaRelatorio>, nomeArquivo: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Exportar CSV")
            .setItems(arrayOf("CSV padrão — UTF-8", "CSV para Excel — com BOM")) { _, which ->
                compartilharCsvResumo(lista, nomeArquivo, withBom = which == 1)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun compartilharCsvResumo(lista: List<VendaRelatorio>, nomeArquivo: String, withBom: Boolean) {
        try {
            val file = File(cacheDir, nomeArquivo)
            file.writeBytes(SalesCsvExporter.encode(lista, withBom))

            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, BusinessIdentity.summary(businessPreferences.businessName))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Exportar/Compartilhar CSV"))
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao exportar CSV.", Toast.LENGTH_LONG).show()
        }
    }

    private fun salvarProjecaoCsvNoUri(uri: Uri, month: String, withBom: Boolean = true) {
        val snapshot = FinancialProjectionCsvExporter.encode(vendasCache, month, withBom)
        contentResolver.openOutputStream(uri, "wt")?.use { it.write(snapshot) }
            ?: error("Não foi possível abrir o destino escolhido.")
    }

    private fun gerarPdfCard(venda: VendaRelatorio) {
        try {
            val file = File(cacheDir, "card_venda_${venda.id_venda.toLong()}.pdf")
            gerarPdfGenerico(file, "Card de venda", listOf(venda), incluirFotos = true)
            compartilharPdf(file)
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao gerar PDF do card: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun gerarPdfResumo(lista: List<VendaRelatorio>, nomeArquivo: String, mesSelecionado: String) {
        try {
            val file = File(cacheDir, nomeArquivo)
            gerarPdfGenerico(file, "Resumo Vendas Simples", lista, mesSelecionado = mesSelecionado)
            compartilharPdf(file)
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao gerar PDF.", Toast.LENGTH_LONG).show()
        }
    }

    private fun gerarPdfCliente(cliente: String, lista: List<VendaRelatorio>) {
        try {
            val nomeSeguro = cliente.replace(" ", "_").replace("/", "_")
            val file = File(cacheDir, "extrato_${nomeSeguro}.pdf")
            gerarPdfGenerico(file, "Extrato Do Cliente: $cliente", lista)
            compartilharPdf(file)
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao gerar extrato PDF.", Toast.LENGTH_LONG).show()
        }
    }

    private fun gerarPdfGenerico(
        file: File, titulo: String, lista: List<VendaRelatorio>, incluirFotos: Boolean = true,
        mesSelecionado: String? = null
    ) {
        val pdf = PdfDocument()

        val titlePaint = Paint().apply {
            textSize = 19f
            isFakeBoldText = true
            color = PdfPalette.primaryDark
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint().apply {
            textSize = 15f
            isFakeBoldText = true
            color = PdfPalette.secondary
            textAlign = Paint.Align.CENTER
        }
        val sectionPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = PdfPalette.primaryDark
        }
        val labelPaint = Paint().apply {
            textSize = 10.5f
            isFakeBoldText = true
            color = PdfPalette.textSecondary
        }
        val valuePaint = Paint().apply {
            textSize = 10.5f
            color = PdfPalette.textPrimary
        }
        val footerPaint = Paint().apply {
            textSize = 9f
            color = PdfPalette.textSecondary
            textAlign = Paint.Align.CENTER
        }
        val linePaint = Paint().apply {
            color = PdfPalette.outline
            strokeWidth = 1f
        }
        val softLinePaint = Paint().apply {
            color = PdfPalette.divider
            strokeWidth = 1f
        }

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
        var canvas = page.canvas
        var y = 42

        fun rodape() {
            canvas.drawLine(40f, 805f, 555f, 805f, softLinePaint)
            canvas.drawText("Documento gerado automaticamente • Vendas Simples • Página $pageNumber", 297f, 822f, footerPaint)
        }

        fun novaPagina() {
            rodape()
            pdf.finishPage(page)
            pageNumber++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
            canvas = page.canvas
            y = 42
        }

        fun garantirEspaco(altura: Int) {
            if (y + altura > 785) novaPagina()
        }

        fun campo(label: String, valor: String) {
            garantirEspaco(16)
            canvas.drawText("$label:", 50f, y.toFloat(), labelPaint)
            canvas.drawText(valor.take(72), 180f, y.toFloat(), valuePaint)
            y += 15
        }

        fun mesPorExtenso(mesAno: String): String {
            if (mesAno.length < 7) return mesAno
            val partes = mesAno.split("-")
            val nomes = listOf("JANEIRO","FEVEREIRO","MARÇO","ABRIL","MAIO","JUNHO","JULHO","AGOSTO","SETEMBRO","OUTUBRO","NOVEMBRO","DEZEMBRO")
            val mes = partes.getOrNull(1)?.toIntOrNull()
            val ano = partes.getOrNull(0) ?: ""
            return if (mes != null && mes in 1..12) "${nomes[mes - 1]} / $ano" else mesAno
        }

        fun periodoRelatorio(): String {
            if (mesSelecionado != null) {
                val calendario = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.YEAR, mesSelecionado.substring(0, 4).toInt())
                    set(Calendar.MONTH, mesSelecionado.substring(5, 7).toInt() - 1)
                }
                return "${BrazilianDates.display("$mesSelecionado-01")} até ${BrazilianDates.display("$mesSelecionado-${calendario.getActualMaximum(Calendar.DAY_OF_MONTH)}")}"
            }
            val datas = lista.mapNotNull { it.data_venda }.filter { it.isNotBlank() }.sorted()
            val inicio = datas.firstOrNull()
            val fim = datas.lastOrNull()
            return when {
                inicio != null && fim != null -> "${BrazilianDates.display(inicio)} até ${BrazilianDates.display(fim)}"
                inicio != null -> BrazilianDates.display(inicio)
                else -> "Não informado"
            }
        }

        fun mesReferencia(): String {
            if (mesSelecionado != null) return mesPorExtenso(mesSelecionado)
            val meses = lista.mapNotNull { it.data_venda }.filter { it.length >= 7 }.map { it.substring(0, 7) }.distinct()
            return if (meses.size == 1) mesPorExtenso(meses.first()) else "Múltiplos meses"
        }

        fun statusVenda(venda: VendaRelatorio): String = when {
            venda.total_pago >= venda.valor_total -> "QUITADO"
            estaVencida(venda) -> "VENCIDO"
            else -> "EM ABERTO"
        }

        val vendasNoMes = mesSelecionado?.let { month -> vendasCache.filter { it.data_venda?.startsWith(month) == true } }
        val vencimentosNoMes = mesSelecionado?.let { FinancialProjection.due(vendasCache, it) }
        val totalVendido = vendasNoMes?.sumOf { it.valor_total } ?: lista.sumOf { it.valor_total }
        val totalPago = lista.sumOf { it.total_pago }
        val faltante = lista.sumOf { it.saldo }
        val clientes = lista.mapNotNull { it.nome_cliente }.filter { it.isNotBlank() }.distinct().size
        val vencidas = lista.count { estaVencida(it) }
        val abertas = lista.count { it.saldo > 0L }
        val valorMedio = if (lista.isNotEmpty()) totalVendido / lista.size else 0L
        val listaDetalhamento = vencimentosNoMes ?: lista
        val tipoRelatorio = when {
            titulo == "Card de venda" -> "CARD DE VENDA"
            mesReferencia() != "Múltiplos meses" -> "RELATÓRIO MENSAL"
            else -> "RELATÓRIO FINANCEIRO"
        }

        val nomeNegocio = businessPreferences.displayName
        // Identidade visual aparece somente na primeira página. As novas páginas
        // começam no topo habitual, sem reservar espaço para repetir o cabeçalho.
        val icon = androidx.core.content.ContextCompat.getDrawable(this, R.mipmap.ic_launcher)
        icon?.let {
            val iconSize = 52f
            val left = (595f - iconSize) / 2f
            it.setBounds(left.toInt(), y, (left + iconSize).toInt(), y + iconSize.toInt())
            it.draw(canvas)
        }
        y += 66
        val imprintPaint = Paint().apply {
            textSize = 9f
            color = PdfPalette.textSecondary
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Gerado pelo Vendas Simples", 297f, y.toFloat(), imprintPaint)
        y += 25
        // O nome usa o valor configurado ou o fallback atual e quebra pela
        // largura real, inclusive quando não há espaços.
        var restanteNome = nomeNegocio
        while (restanteNome.isNotEmpty()) {
            val tamanho = titlePaint.breakText(restanteNome, true, 495f, null).coerceAtLeast(1)
            canvas.drawText(restanteNome.substring(0, tamanho), 297f, y.toFloat(), titlePaint)
            restanteNome = restanteNome.substring(tamanho)
            y += 24
        }
        canvas.drawText(tipoRelatorio, 297f, y.toFloat(), subtitlePaint)
        y += 26

        campo("Mês De Referência", mesReferencia())
        campo("Período", periodoRelatorio())
        campo("Emitido Em", BrazilianDates.display(hoje))
        y += 10
        canvas.drawLine(40f, y.toFloat(), 555f, y.toFloat(), linePaint)
        y += 22

        canvas.drawText("Resumo Executivo", 40f, y.toFloat(), sectionPaint)
        y += 18
        campo("Total De Clientes", clientes.toString())
        if (mesSelecionado != null) {
            campo("Clientes Em Débito", lista.filter { it.saldo > 0L }.mapNotNull { it.nome_cliente }.distinct().size.toString())
        }
        campo(if (mesSelecionado != null) "Vendas registradas no mês (data da venda)" else "Total de vendas/cards", lista.size.toString())
        campo("Valor Vendido", moeda.format(totalVendido))
        campo(if (mesSelecionado != null) "Pago acumulado das vendas do mês" else "Valor pago acumulado", moeda.format(totalPago))
        campo(if (mesSelecionado != null) "Saldo atual das vendas do mês" else "Saldo em aberto", moeda.format(faltante))
        campo("Valor Médio Por Venda", moeda.format(valorMedio))
        campo("Parcelas/Cards Em Aberto", abertas.toString())
        campo("Vendas Vencidas", vencidas.toString())
        if (mesSelecionado != null) {
            y += 10
            canvas.drawText("Projeção por vencimento", 40f, y.toFloat(), sectionPaint)
            y += 18
            campo("Parcelas detalhadas por vencimento", vencimentosNoMes.orEmpty().size.toString())
            campo("Vendas realizadas no mês (data da venda)", moeda.format(totalVendido))
            campo("Parcelas com vencimento no mês", moeda.format(vencimentosNoMes.orEmpty().sumOf { it.valor_total }))
            campo("A receber no mês", moeda.format(vencimentosNoMes.orEmpty().sumOf { it.saldo.coerceAtLeast(0L) }))
            campo("Pagamentos registrados no mês", moeda.format(FinancialProjection.receivedByPaymentDate(vendasCache, mesSelecionado)))
        }
        y += 10
        canvas.drawLine(40f, y.toFloat(), 555f, y.toFloat(), linePaint)
        y += 22

        canvas.drawText("Detalhamento", 40f, y.toFloat(), sectionPaint)
        y += 22

        listaDetalhamento.sortedBy { it.data_vencimento ?: "" }.forEachIndexed { index, venda ->
            garantirEspaco(168)
            canvas.drawText("Registro ${index + 1}", 40f, y.toFloat(), sectionPaint)
            y += 18
            campo("Cliente", venda.nome_cliente ?: "-")
            campo("Descrição", venda.descricao ?: "-")
            campo("Data Da Compra", BrazilianDates.display(venda.data_venda ?: "-"))
            campo("Data De Vencimento", BrazilianDates.display(venda.data_vencimento ?: "-"))
            campo("Parcela", "${venda.parcela_atual ?: 1}/${venda.parcelas ?: 1}")
            campo("Valor Da Venda", moeda.format(venda.valor_total))
            campo("Valor Pago", moeda.format(venda.total_pago))
            campo("Saldo Faltante", moeda.format(venda.saldo))
            campo("Status", statusVenda(venda))
            if (incluirFotos) {
                localDb.getFotosVenda(venda.id_venda_pai).forEachIndexed foto@{ fotoIndice, bytes ->
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@foto
                    try {
                        val escala = minOf(420f / bitmap.width, 260f / bitmap.height, 1f)
                        val largura = bitmap.width * escala
                        val altura = bitmap.height * escala
                        garantirEspaco(altura.toInt() + 34)
                        canvas.drawText("Foto ${fotoIndice + 1}", 50f, y.toFloat(), labelPaint)
                        y += 12
                        canvas.drawBitmap(
                            bitmap, null,
                            RectF(50f, y.toFloat(), 50f + largura, y + altura),
                            Paint(Paint.FILTER_BITMAP_FLAG)
                        )
                        y += altura.toInt() + 12
                    } finally {
                        bitmap.recycle()
                    }
                }
            }
            y += 8
            canvas.drawLine(40f, y.toFloat(), 555f, y.toFloat(), softLinePaint)
            y += 18
        }

        rodape()
        pdf.finishPage(page)
        pdf.writeTo(FileOutputStream(file))
        pdf.close()
    }

    private fun compartilharPdf(file: File) {
        val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, BusinessIdentity.summary(businessPreferences.businessName))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Compartilhar PDF"))
    }

    private fun confirmarDeletarCard(venda: VendaRelatorio) {
        val msg = "Deseja deletar este card de venda?\n\n" +
                "Cliente: ${venda.nome_cliente ?: "-"}\n" +
                "Vencimento: ${BrazilianDates.display(venda.data_vencimento ?: "-")}\n" +
                "Valor: ${moeda.format(venda.valor_total)}\n\n" +
                "Esta ação remove a venda e os pagamentos vinculados do SQLite."

        MaterialAlertDialogBuilder(this)
            .setTitle("Deletar Card")
            .setView(painelMensagem(msg, aviso = true))
            .setPositiveButton("Deletar") { _, _ ->
                deletarCardVenda(venda)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deletarCardVenda(venda: VendaRelatorio) {
        try {
            localDb.deletarVenda(venda.id_venda.toLong().toString())
            Toast.makeText(this, "Card deletado do banco local.", Toast.LENGTH_SHORT).show()
            carregarRelatorio { abrirListaVendas() }
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao deletar: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun abrirDialogVenda(vendaExistente: VendaRelatorio?) {
        fotosRascunho.clear()
        listaFotosRascunho = null
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(4))
        }

        val nomes = vendasCache.mapNotNull { it.nome_cliente }.filter { it.isNotBlank() }.distinct().sorted()

        val nomeCliente = AutoCompleteTextView(this).apply {
            hint = "Nome Do Cliente"
            textSize = 16f
            threshold = 0
            setTextColor(ContextCompat.getColorStateList(this@MainActivity, R.color.input_text))
            setHintTextColor(corTextoSecundario)
            backgroundTintList = ContextCompat.getColorStateList(this@MainActivity, R.color.field_stroke)
            setAdapter(ArrayAdapter(this@MainActivity, android.R.layout.simple_dropdown_item_1line, nomes))
            setOnClickListener { showDropDown() }
            setText(vendaExistente?.nome_cliente ?: "")
        }

        val valor = campo("Valor Total").apply {
            setText(vendaExistente?.valor_total?.takeIf { it > 0L }?.let(::decimalText) ?: "")
        }

        val parcelas = campo("Parcelas").apply {
            setText((vendaExistente?.parcelas ?: 1).coerceAtLeast(1).toString())
        }

        val data = campo("Data Da Compra").apply {
            setText(BrazilianDates.display(vendaExistente?.data_venda ?: hoje))
            isFocusable = false
            isClickable = true
            setOnClickListener { abrirCalendario(this) }
        }

        val descricao = campo("Descrição Da Venda").apply {
            setText(vendaExistente?.descricao ?: "")
            minLines = 2
            maxLines = 3
            gravity = Gravity.TOP
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }

        layout.addView(campoRotulado("Nome:", nomeCliente))
        if (resources.configuration.screenWidthDp >= 360 && resources.configuration.fontScale <= 1.3f) {
            val valores = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            valores.addView(campoRotulado("Valor total:", valor), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f))
            valores.addView(campoRotulado("Parcelas:", parcelas), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = dp(8) })
            layout.addView(valores)
        } else {
            layout.addView(campoRotulado("Valor total:", valor))
            layout.addView(campoRotulado("Parcelas:", parcelas))
        }
        layout.addView(campoRotulado("Data da compra:", data))
        layout.addView(campoRotulado("Descrição:", descricao))

        if (vendaExistente == null) {
            layout.addView(texto("Fotos do produto (opcional):", 14f, true))
            layout.addView(criarBotoesFoto(), LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) })
            listaFotosRascunho = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            layout.addView(listaFotosRascunho)
        }

        val campos = listOf(nomeCliente, valor, parcelas, data, descricao)
        val inicial = campos.map { it.text.toString() }
        val scroll = ScrollView(this).apply { addView(layout) }
        MaterialAlertDialogBuilder(this)
            .setTitle(if (vendaExistente == null) "Nova Venda" else "Editar Card")
            .setView(scroll)
            .setPositiveButton("Salvar", null)
            .setNegativeButton("Cancelar", null)
            .create()
            .apply {
                setCanceledOnTouchOutside(false)
                fun cancelarFormulario() {
                    if (campos.map { it.text.toString() } == inicial && fotosRascunho.isEmpty()) dismiss()
                    else MaterialAlertDialogBuilder(this@MainActivity)
                        .setTitle("Descartar alterações?")
                        .setMessage("As alterações desta venda ainda não foram salvas.")
                        .setNegativeButton("Continuar editando", null)
                        .setPositiveButton("Descartar") { _, _ -> dismiss() }.show()
                }
                setOnKeyListener { _, key, event ->
                    if (key == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                        cancelarFormulario(); true
                    } else key == KeyEvent.KEYCODE_BACK
                }
                val dialogBack = if (Build.VERSION.SDK_INT >= 33) android.window.OnBackInvokedCallback { cancelarFormulario() } else null
                setOnShowListener {
                    if (Build.VERSION.SDK_INT >= 33 && dialogBack != null) window?.onBackInvokedDispatcher?.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, dialogBack)
                    window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                    window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.85).toInt())
                    getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener { cancelarFormulario() }
                    getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val valorVenda = parseCentavos(valor.text.toString()) ?: 0L
                        val qtParcelas = (parcelas.text.toString().toIntOrNull() ?: 1).coerceAtLeast(1)

                        if (nomeCliente.text.toString().trim().isEmpty() || data.text.toString().trim().isEmpty() || valorVenda <= 0L) {
                            Toast.makeText(this@MainActivity, "Preencha Nome, Data E Valor.", Toast.LENGTH_LONG).show()
                            return@setOnClickListener
                        }

                        if (vendaExistente == null) {
                            val request = NovaVendaRequest(
                                nome_cliente = nomeCliente.text.toString(),
                                descricao = descricao.text.toString(),
                                valor_total = valorVenda,
                                parcelas = qtParcelas,
                                data_venda = BrazilianDates.storage(data.text.toString())
                            )
                            try {
                                localDb.novaVenda(request, fotosRascunho)
                                Toast.makeText(this@MainActivity, "Venda cadastrada no SQLite.", Toast.LENGTH_SHORT).show()
                                carregarRelatorio { abrirListaVendas() }
                            } catch (e: Exception) {
                                Toast.makeText(this@MainActivity, "Erro ao cadastrar: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            val request = AtualizarVendaRequest(
                                id_venda = vendaExistente.id_venda.toLong().toString(),
                                nome_cliente = nomeCliente.text.toString(),
                                descricao = descricao.text.toString(),
                                valor_total = valorVenda,
                                parcelas = qtParcelas,
                                parcela_atual = vendaExistente.parcela_atual ?: 1,
                                data_venda = BrazilianDates.storage(data.text.toString()),
                                data_vencimento = vendaExistente.data_vencimento ?: BrazilianDates.storage(data.text.toString())
                            )
                            try {
                                localDb.atualizarVenda(request)
                                Toast.makeText(this@MainActivity, "Card atualizado no SQLite.", Toast.LENGTH_SHORT).show()
                                carregarRelatorio { abrirListaVendas() }
                            } catch (e: Exception) {
                                Toast.makeText(this@MainActivity, "Erro ao atualizar: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }

                        dismiss()
                    }
                }
                setOnDismissListener {
                    if (Build.VERSION.SDK_INT >= 33 && dialogBack != null) window?.onBackInvokedDispatcher?.unregisterOnBackInvokedCallback(dialogBack)
                    listaFotosRascunho = null
                    fotosRascunho.clear()
                    arquivoCamera?.delete()
                    arquivoCamera = null
                }
            }
            .show()
    }

    private fun abrirNovaVendaOuDesbloqueio() {
        val gate = FreeSalesGate()
        if (billingEntitlement.currentState(localDb.totalVendas()) == EntitlementState.FULL_ACCESS || gate.canCreateSale(localDb.totalVendas(), fullAccess = false)) {
            abrirDialogVenda(null)
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Desbloqueie novas vendas")
            .setMessage("O plano FREE permite até 30 vendas. Seus dados, consultas, relatórios e pagamentos continuam disponíveis. Desbloqueie a Licença Completa para cadastrar a próxima venda.")
            .setPositiveButton(fullAccessPrice?.let { "Comprar — $it" } ?: "Preço indisponível") { _, _ ->
                billingGateway.buy(this)
            }
            .setNegativeButton("Cancelar", null)
            .create().apply {
                setOnShowListener { getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = fullAccessPrice != null }
            }.show()
    }

    private fun adicionarFotoRascunho(uri: Uri) {
        try {
            val bytes = comprimirFoto(uri)
            fotosRascunho += bytes
            atualizarFotosRascunho()
        } catch (e: Exception) {
            Toast.makeText(this, "Não foi possível adicionar a foto: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun comprimirFoto(uri: Uri): ByteArray {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri).use { entrada ->
            requireNotNull(entrada) { "Imagem indisponível." }
            BitmapFactory.decodeStream(entrada, null, limites)
        }
        require(limites.outWidth > 0 && limites.outHeight > 0) { "Arquivo de imagem inválido." }
        val opcoes = BitmapFactory.Options().apply { inSampleSize = 1 }
        while (limites.outWidth / opcoes.inSampleSize > 1600 || limites.outHeight / opcoes.inSampleSize > 1600) {
            opcoes.inSampleSize *= 2
        }
        val original = contentResolver.openInputStream(uri).use { entrada ->
            requireNotNull(entrada) { "Imagem indisponível." }
            BitmapFactory.decodeStream(entrada, null, opcoes)
        } ?: error("Não foi possível ler a imagem.")
        val orientacao = if (Build.VERSION.SDK_INT >= 24) {
            contentResolver.openInputStream(uri).use { entrada ->
                entrada?.let { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
                    ?: ExifInterface.ORIENTATION_NORMAL
            }
        } else ExifInterface.ORIENTATION_NORMAL
        val graus = when (orientacao) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val bitmap = if (graus != 0f) Bitmap.createBitmap(
            original, 0, 0, original.width, original.height, Matrix().apply { postRotate(graus) }, true
        ) else original
        val saida = ByteArrayOutputStream()
        try {
            check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, saida)) { "Falha ao comprimir imagem." }
            return saida.toByteArray()
        } finally {
            if (bitmap !== original) original.recycle()
            bitmap.recycle()
        }
    }

    private fun atualizarFotosRascunho() {
        val lista = listaFotosRascunho ?: return
        lista.removeAllViews()
        fotosRascunho.forEachIndexed { indice, bytes ->
            val horizontal = resources.configuration.screenWidthDp >= 360 && resources.configuration.fontScale <= 1.3f
            val linha = LinearLayout(this).apply {
                orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(4), 0, dp(4))
            }
            linha.addView(ImageView(this).apply {
                setImageBitmap(decodificarMiniatura(bytes))
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = "Ver foto ${indice + 1}"
                isFocusable = true
                setOnClickListener { mostrarFoto(bytes) }
            }, LinearLayout.LayoutParams(dp(72), dp(72)))
            linha.addView(botaoVoltar("Remover foto ${indice + 1}") {
                fotosRascunho.removeAt(indice)
                atualizarFotosRascunho()
            }.apply {
                minWidth = dp(48)
                minHeight = dp(48)
                contentDescription = "Remover foto ${indice + 1} de ${fotosRascunho.size}"
            }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                if (horizontal) leftMargin = dp(16) else topMargin = dp(16)
            })
            lista.addView(linha)
        }
    }

    private fun decodificarMiniatura(bytes: ByteArray): Bitmap? {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, limites)
        val opcoes = BitmapFactory.Options().apply { inSampleSize = 1 }
        while (limites.outWidth / opcoes.inSampleSize > 256 || limites.outHeight / opcoes.inSampleSize > 256) {
            opcoes.inSampleSize *= 2
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opcoes)
    }

    private fun mostrarFoto(bytes: ByteArray) {
        val imagem = ImageView(this).apply {
            setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            adjustViewBounds = true
        }
        MaterialAlertDialogBuilder(this).setView(imagem).setPositiveButton("Fechar", null).show()
    }

    private fun dataPagamentoLocal(venda: VendaRelatorio): String {
        return BrazilianDates.display(venda.data_pagamento?.takeIf { it.isNotBlank() } ?: "Não informada")
    }

    private fun abrirDialogCorrigirPagamento(venda: VendaRelatorio) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(8), dp(28), dp(8))
        }

        layout.addView(texto("Valor Pago Atual: ${moeda.format(venda.total_pago)}", 15f, false))
        layout.addView(texto("Informe o valor total correto pago. Agora é possível aumentar ou reduzir.", 14f, false))

        val valorCorreto = campo("Valor Correto Pago").apply { setText(decimalText(venda.total_pago)) }
        val data = campo("Data Da Correção").apply {
            setText(BrazilianDates.display(dataPagamentoLocal(venda).takeIf { it != "Não informada" } ?: hoje))
            isFocusable = false
            isClickable = true
            setOnClickListener { abrirCalendario(this) }
        }

        layout.addView(campoRotulado("Valor pago correto:", valorCorreto))
        layout.addView(campoRotulado("Data da correção:", data))

        MaterialAlertDialogBuilder(this)
            .setTitle("Corrigir Valor Pago")
            .setView(layout)
            .setPositiveButton("Salvar") { _, _ ->
                val correto = parseCentavos(valorCorreto.text.toString()) ?: -1L
                if (correto < 0L || correto > venda.valor_total) {
                    Toast.makeText(this, "Informe um valor entre zero e o valor da venda.", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                try {
                    localDb.corrigirPagamentoTotal(venda.id_venda.toLong().toString(), BrazilianDates.storage(data.text.toString()), correto)
                    Toast.makeText(this, "Pagamento corrigido no SQLite.", Toast.LENGTH_SHORT).show()
                    carregarRelatorio { abrirListaVendas() }
                } catch (e: Exception) {
                    Toast.makeText(this, "Erro ao corrigir: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun compartilharResumoPeriodoWhatsApp(lista: List<VendaRelatorio>) {
        compartilharResumoPeriodoImagem()
    }

    private fun compartilharResumoPeriodoImagem() {
        try {
            val bitmap = Bitmap.createBitmap(content.width, content.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            content.draw(canvas)

            val file = File(cacheDir, "resumo_vendas_simples.png")
            val output = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            output.flush()
            output.close()

            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, BusinessIdentity.summary(businessPreferences.businessName))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                setPackage("com.whatsapp")
            }

            try {
                startActivity(intent)
            } catch (e: Exception) {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, BusinessIdentity.summary(businessPreferences.businessName))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(share, "Compartilhar resumo"))
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Não foi possível gerar a imagem do resumo.", Toast.LENGTH_LONG).show()
        }
    }

    private fun abrirDialogPagamento(venda: VendaRelatorio) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(8), dp(28), dp(8))
        }

        layout.addView(texto("Cliente: ${venda.nome_cliente ?: "-"}\nFaltante Atual: ${moeda.format(venda.saldo)}", 15f, false))

        val valor = campo("Valor Pago")
        val data = campo("Data Do Pagamento").apply {
            setText(BrazilianDates.display(hoje))
            isFocusable = false
            isClickable = true
            setOnClickListener { abrirCalendario(this) }
        }

        layout.addView(campoRotulado("Valor pago:", valor))
        layout.addView(campoRotulado("Data do pagamento:", data))

        MaterialAlertDialogBuilder(this)
            .setTitle("Registrar Pagamento")
            .setView(layout)
            .setPositiveButton("Salvar") { _, _ ->
                val valorPago = parseCentavos(valor.text.toString()) ?: 0L
                if (valorPago <= 0L || valorPago > venda.saldo) {
                    Toast.makeText(this, "Informe um valor válido de até ${moeda.format(venda.saldo)}.", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                try {
                    val request = NovoPagamentoRequest(
                        id_venda = venda.id_venda.toLong().toString(),
                        data_pagamento = BrazilianDates.storage(data.text.toString()),
                        valor_pago = valorPago
                    )
                    localDb.novoPagamento(request)
                    Toast.makeText(this, "Pagamento registrado no SQLite.", Toast.LENGTH_SHORT).show()
                    carregarRelatorio { abrirListaVendas() }
                } catch (e: Exception) {
                    Toast.makeText(this, "Erro ao registrar pagamento: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    
private fun criarCanalNotificacoes() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                "vendas_simples_vencimentos",
                "Vencimentos Vendas Simples",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            canal.description = "Avisos de vendas vencidas ou próximas do vencimento"
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    private fun notificarVencimentos() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return

        val vencidas = vendasCache.filter { estaVencida(it) }
        val vencendoHoje = vendasCache.filter {
            (it.data_vencimento ?: "") == hoje && it.saldo > 0L
        }

        val totalAlertas = vencidas.size + vencendoHoje.size
        if (totalAlertas == 0) return

        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val texto = when {
            vencidas.isNotEmpty() -> "${vencidas.size} venda(s) vencida(s) precisam de atenção."
            else -> "${vencendoHoje.size} venda(s) vencem hoje."
        }

        val notification = NotificationCompat.Builder(this, "vendas_simples_vencimentos")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Vendas Simples")
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(2026, notification)
    }



    private fun atualizarAvisosSemInterromperTela() {
        try { notificarVencimentos() }
        catch (_: Exception) { Log.w("VendasSimples", "Não foi possível emitir o aviso de vencimentos.") }
    }

    private fun carregarRelatorio(aoFinalizar: (() -> Unit)? = null) {
        try {
            statusText.text = "Carregando Dados Do SQLite..."
            vendasCache = localDb.getRelatorio()
            statusText.text = "Dados locais | ${vendasCache.size} cards"
            atualizarAvisosSemInterromperTela()
            aoFinalizar?.invoke()
        } catch (e: Exception) {
            statusText.text = "Erro No Banco Local: ${e.message}"
        }
    }

    private fun abrirCalendario(campoData: EditText) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, ano, mes, dia ->
                campoData.setText(String.format(Locale("pt", "BR"), "%02d/%02d/%04d", dia, mes + 1, ano))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun linhaBotoes(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun botaoQuadrado(titulo: String, subtitulo: String, peso: Float, acao: () -> Unit): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(16), dp(12), dp(16))
            background = fundoArredondadoComBorda(corSuperficie, 26f, corBorda)
            isClickable = true
            setOnClickListener { acao() }
        }

        card.addView(TextView(this).apply {
            text = titulo
            textSize = if (resources.displayMetrics.widthPixels < 900) 17f else 19f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(corPrimariaEscura)
        })

        card.addView(TextView(this).apply {
            text = subtitulo
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(corDestaque)
        })

        val params = LinearLayout.LayoutParams(0, dp(96), peso)
        params.setMargins(dp(5), dp(5), dp(5), dp(5))
        card.layoutParams = params
        return card
    }

    private fun botaoOpcaoMenu(texto: String, destrutiva: Boolean, acao: () -> Unit): TextView =
        TextView(this).apply {
            text = texto
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(if (destrutiva) corErroTexto else corPrimariaEscura)
            setPadding(dp(16), dp(13), dp(16), dp(13))
            background = fundoArredondadoComBorda(
                if (destrutiva) corVencido else corSuperficie,
                18f,
                if (destrutiva) corErroContorno else corBorda
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { acao() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(4), 0, dp(4)) }
        }

    private fun botaoVoltar(texto: String, acao: () -> Unit): Button = Button(this).apply {
        layoutParams = margemCard()
        text = texto
        textSize = 14f
        isAllCaps = false
        val secundaria = texto.startsWith("Voltar", ignoreCase = true) ||
                texto.startsWith("Limpar", ignoreCase = true) ||
                texto.startsWith("Cancelar", ignoreCase = true)
        setTextColor(ContextCompat.getColorStateList(
            this@MainActivity,
            if (secundaria) R.color.secondary_button_text else R.color.primary_button_text
        ))
        backgroundTintList = ContextCompat.getColorStateList(
            this@MainActivity,
            if (secundaria) R.color.secondary_button_background else R.color.primary_button_background
        )
        background = if (secundaria) {
            fundoArredondadoComBorda(corSuperficie, 22f, corBorda)
        } else {
            fundoArredondado(corPrimaria, 22f)
        }
        minHeight = dp(50)
        setPadding(dp(16), dp(8), dp(16), dp(8))
        setOnClickListener { acao() }
        val moverParaFim = texto.equals("Voltar", ignoreCase = true) ||
                texto.equals("Selecionar Outro Mês", ignoreCase = true) ||
                texto.equals("Gerar Extrato PDF", ignoreCase = true)
        if (moverParaFim) {
            post {
                val pai = parent
                if (pai === content) {
                    content.removeView(this)
                    content.addView(this)
                    if (!texto.equals("Voltar", ignoreCase = true)) {
                        val voltar = (0 until content.childCount)
                            .map { content.getChildAt(it) }
                            .firstOrNull { it is Button && it.text.toString().equals("Voltar", ignoreCase = true) }
                        if (voltar != null) {
                            content.removeView(voltar)
                            content.addView(voltar)
                        }
                    }
                }
            }
        }
    }

    private fun adicionarCardResumo(
        titulo: String, valor: String, acao: (() -> Unit)? = null
    ) {
        content.addView(criarCardResumo(titulo, valor, acao = acao), margemCardResumo())
    }

    private fun criarCardResumo(
        titulo: String,
        valor: String,
        descricao: String? = null,
        acao: (() -> Unit)? = null
    ): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = fundoArredondadoComBorda(corSuperficie, 22f, corBorda)
        }
        card.addView(texto(titulo, 13f, false).apply { setTextColor(corTextoSecundario) })
        card.addView(texto(valor, if (resources.displayMetrics.widthPixels < 900) 18f else 21f, true))
        if (!descricao.isNullOrBlank()) {
            card.addView(texto(descricao, 12f, false).apply { setTextColor(corTextoSecundario) })
        }
        if (acao != null) {
            card.isClickable = true
            card.isFocusable = true
            card.setOnClickListener { acao() }
        }
        return card
    }

    private fun margemCardResumo(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, dp(5), 0, dp(5))
        }

    private fun texto(valor: String, tamanho: Float, negrito: Boolean): TextView = TextView(this).apply {
        text = valor
        textSize = tamanho
        setTextColor(corTexto)
        if (negrito) typeface = Typeface.DEFAULT_BOLD
    }

    private fun campoRotulado(rotulo: String, input: EditText): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(9), dp(12), dp(5))
        background = fundoArredondadoComBorda(corSuperficie, 18f, corBorda)

        addView(texto(rotulo, 12f, true).apply {
            setTextColor(corPrimariaEscura)
            setPadding(dp(2), 0, dp(2), 0)
        })

        addView(
            input,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, dp(5), 0, dp(5)) }
    }

    private fun campo(hint: String): EditText = EditText(this).apply {
        this.hint = hint
        textSize = if (hint.startsWith("Pesquisar", ignoreCase = true)) 14f else 16f
        setTextColor(ContextCompat.getColorStateList(this@MainActivity, R.color.input_text))
        setHintTextColor(corTextoSecundario)
        backgroundTintList = ContextCompat.getColorStateList(this@MainActivity, R.color.field_stroke)
    }

    private fun margemCard(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, dp(8), 0, dp(8))
        }

    private fun fundoArredondado(cor: Int, raio: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(cor)
            cornerRadius = raio
        }

    private fun fundoArredondadoComBorda(cor: Int, raio: Float, corBorda: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(cor)
            cornerRadius = raio
            setStroke(1, corBorda)
        }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()
}

private class CurrencyFormatter {
    private val formatter = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    fun format(cents: Long): String = formatter.format(cents / 100.0)
    fun format(value: Double): String = formatter.format(value)
}

/** Paleta fixa de impressão: o tema de tela não muda a aparência dos PDFs existentes. */
private object PdfPalette {
    val primaryDark = Color.rgb(30, 58, 95)
    val secondary = Color.rgb(71, 85, 105)
    val textPrimary = Color.rgb(30, 41, 59)
    val textSecondary = Color.rgb(100, 116, 139)
    val outline = Color.rgb(203, 213, 225)
    val divider = Color.rgb(226, 232, 240)
}



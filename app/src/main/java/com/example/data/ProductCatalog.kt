package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Watch
import com.example.R

object ProductCatalog {
    val items: List<Product> = listOf(
        // ELETRÔNICOS (6)
        Product(
            id = 1,
            sku = "QA-EL-001",
            name = "Fone Bluetooth ANC Studio",
            category = ProductCategory.ELETRONICOS,
            price = 549.90,
            rating = 4.9,
            reviewCount = 312,
            shortDescription = "Cancelamento de ruído ativo e 40h de bateria.",
            fullDescription = "Fone over-ear com cancelamento de ruído híbrido de até 42dB, drivers de 40mm de alta fidelidade e conexão multiponto Bluetooth 5.3. Ideal para concentração durante sessões longas de desenvolvimento e debugging.",
            specs = listOf("Bluetooth 5.3 Multiponto", "Bateria até 40 horas", "Carga rápida USB-C (10min = 5h)"),
            imageRes = R.drawable.img_cat_electronics,
            icon = Icons.Rounded.Headphones,
            badgeLabel = "Mais vendido"
        ),
        Product(
            id = 2,
            sku = "QA-EL-002",
            name = "Teclado Mecânico Compacto 75%",
            category = ProductCategory.ELETRONICOS,
            price = 429.00,
            rating = 4.8,
            reviewCount = 198,
            shortDescription = "Switches táteis hot-swappable e layout ABNT2.",
            fullDescription = "Teclado mecânico compacto com estrutura em alumínio anodizado, keycaps PBT double-shot e iluminação branca ajustável. Switches silenciosos ideais para escritórios e gravação de aulas.",
            specs = listOf("Switches Brown Hot-Swap", "Conexão Tri-mode (USB-C/BT/2.4G)", "Layout compacto 84 teclas"),
            imageRes = R.drawable.img_cat_electronics,
            icon = Icons.Rounded.Keyboard,
            badgeLabel = "QA Pick"
        ),
        Product(
            id = 3,
            sku = "QA-EL-003",
            name = "Smartwatch Pulse QA Edition",
            category = ProductCategory.ELETRONICOS,
            price = 799.00,
            rating = 4.7,
            reviewCount = 145,
            shortDescription = "Tela AMOLED 1.43\", GPS integrado e notificações.",
            fullDescription = "Relógio inteligente com monitoramento contínuo, GPS de dupla frequência, resistência à água 5ATM e autonomia de até 12 dias. Perfeito para testar notificações em dispositivos pareados.",
            specs = listOf("Tela AMOLED 60Hz", "Resistência 5ATM", "Bateria de 12 dias"),
            imageRes = R.drawable.img_cat_electronics,
            icon = Icons.Rounded.Watch
        ),
        Product(
            id = 4,
            sku = "QA-EL-004",
            name = "Monitor Portátil USB-C 15.6\" FHD",
            category = ProductCategory.ELETRONICOS,
            price = 1190.00,
            rating = 4.8,
            reviewCount = 87,
            shortDescription = "Painel IPS antirreflexo para setups móveis.",
            fullDescription = "Segunda tela ultrafina com alimentação e vídeo por um único cabo USB-C. Excelente para manter logs do Appium Server visíveis ao lado da IDE durante a execução de suítes de testes.",
            specs = listOf("Resolução 1920x1080 IPS", "Espessura de 6mm", "Capa magnética inclusa"),
            imageRes = R.drawable.img_cat_electronics,
            icon = Icons.Rounded.Monitor
        ),
        Product(
            id = 5,
            sku = "QA-EL-005",
            name = "Webcam 4K Auto-Focus HDR",
            category = ProductCategory.ELETRONICOS,
            price = 389.90,
            rating = 4.6,
            reviewCount = 210,
            shortDescription = "Lente de vidro com microfone duplo e tampa física.",
            fullDescription = "Webcam profissional com ajuste automático de exposição para ambientes com pouca luz, enquadramento nítido e obturador de privacidade integrado.",
            specs = listOf("4K a 30fps / 1080p a 60fps", "Campo de visão 82°", "Tampa de privacidade integrada"),
            imageRes = R.drawable.img_cat_electronics,
            icon = Icons.Rounded.Videocam
        ),
        Product(
            id = 6,
            sku = "QA-EL-006",
            name = "Microfone Condensador USB Studio",
            category = ProductCategory.ELETRONICOS,
            price = 319.50,
            rating = 4.9,
            reviewCount = 164,
            shortDescription = "Captação cardioide cristalina com botão mute tátil.",
            fullDescription = "Microfone plug-and-play para aulas, podcasts e reuniões técnicas. Possui controle de ganho frontal, saída P2 para monitoramento em tempo real e filtro pop integrado.",
            specs = listOf("Padrão Cardioide 24-bit/96kHz", "Mute capacitivo com LED", "Base antivibração inclusa"),
            imageRes = R.drawable.img_cat_electronics,
            icon = Icons.Rounded.Mic
        ),

        // LIVROS (6)
        Product(
            id = 7,
            sku = "QA-LV-007",
            name = "Automação Mobile com Appium na Prática",
            category = ProductCategory.LIVROS,
            price = 129.90,
            rating = 5.0,
            reviewCount = 428,
            shortDescription = "Do UiAutomator2 ao CI/CD com Page Objects.",
            fullDescription = "Guia completo para SDETs e engenheiros de QA. Aborda estratégias de seletores resilientes (resource-id, accessibility id, XPath), Explicit Waits, Page Object Model e execução paralela em device farms.",
            specs = listOf("384 páginas • Edição Atualizada", "Exemplos em Java, Python e TypeScript", "Capítulo exclusivo de CI/CD"),
            imageRes = R.drawable.img_cat_books,
            icon = Icons.Rounded.AutoStories,
            badgeLabel = "Lançamento"
        ),
        Product(
            id = 8,
            sku = "QA-LV-008",
            name = "Engenharia de Qualidade Ágil",
            category = ProductCategory.LIVROS,
            price = 98.00,
            rating = 4.8,
            reviewCount = 215,
            shortDescription = "Pirâmide de testes, shift-left e métricas reais.",
            fullDescription = "Aprenda como estruturar cultura de qualidade em squads ágeis, equilibrando testes unitários, de contrato, integração e E2E mobile sem gerar gargalos na esteira de entrega.",
            specs = listOf("296 páginas • Capa Brochura", "Estudos de caso reais", "Checklists de prontidão (DoD)"),
            imageRes = R.drawable.img_cat_books,
            icon = Icons.Rounded.MenuBook
        ),
        Product(
            id = 9,
            sku = "QA-LV-009",
            name = "Arquitetura Limpa para Apps Mobile",
            category = ProductCategory.LIVROS,
            price = 114.90,
            rating = 4.9,
            reviewCount = 176,
            shortDescription = "MVVM, injeção de dependências e testabilidade.",
            fullDescription = "Como projetar aplicativos Android e multiplataforma desacoplados, com camadas claras entre domínio, repositório e interface para facilitar testes automatizados rápidos e determinísticos.",
            specs = listOf("340 páginas", "Diagramas de fluxo MVVM", "Padrões de Fake Repositories"),
            imageRes = R.drawable.img_cat_books,
            icon = Icons.Rounded.AutoStories
        ),
        Product(
            id = 10,
            sku = "QA-LV-010",
            name = "Testes de API e Contratos REST",
            category = ProductCategory.LIVROS,
            price = 89.90,
            rating = 4.7,
            reviewCount = 132,
            shortDescription = "Validação de schemas, mocks e resiliência de rede.",
            fullDescription = "Domine estratégias de testes de APIs RESTful e GraphQL, simulação de latência, tratamento de erros 4xx/5xx e criação de massa de dados confiável para testes E2E.",
            specs = listOf("260 páginas", "Padrões OpenAPI e JSON Schema", "Estratégias de Mocking"),
            imageRes = R.drawable.img_cat_books,
            icon = Icons.Rounded.MenuBook
        ),
        Product(
            id = 11,
            sku = "QA-LV-011",
            name = "Kotlin Moderno para Testadores",
            category = ProductCategory.LIVROS,
            price = 105.00,
            rating = 4.8,
            reviewCount = 94,
            shortDescription = "Corrotinas, DSLs de asserção e testes expressivos.",
            fullDescription = "Introdução prática à linguagem Kotlin voltada para profissionais de automação que desejam escrever scripts legíveis, seguros quanto a nulos e altamente manuteníveis.",
            specs = listOf("312 páginas", "Exercícios práticos por capítulo", "Foco em JUnit5 e Compose Testing"),
            imageRes = R.drawable.img_cat_books,
            icon = Icons.Rounded.AutoStories
        ),
        Product(
            id = 12,
            sku = "QA-LV-012",
            name = "Manual de Segurança em Apps Mobile",
            category = ProductCategory.LIVROS,
            price = 139.00,
            rating = 4.9,
            reviewCount = 118,
            shortDescription = "OWASP MASVS, armazenamento seguro e pentest.",
            fullDescription = "Referência essencial baseada no padrão OWASP Mobile Application Security para identificar vulnerabilidades de autenticação, armazenamento local e tráfego de rede.",
            specs = listOf("410 páginas", "Mapeamento OWASP MASVS", "Guias de inspeção de tráfego"),
            imageRes = R.drawable.img_cat_books,
            icon = Icons.Rounded.MenuBook
        ),

        // ACESSÓRIOS (6)
        Product(
            id = 13,
            sku = "QA-AC-013",
            name = "Mouse Ergonômico Vertical Pro",
            category = ProductCategory.ACESSORIOS,
            price = 219.90,
            rating = 4.7,
            reviewCount = 267,
            shortDescription = "Ângulo natural de 57°, DPI ajustável e silencioso.",
            fullDescription = "Projetado para reduzir tensão no punho durante longas jornadas de análise de relatórios e escrita de scripts. Alterna entre até 3 dispositivos via Bluetooth ou receptor USB.",
            specs = listOf("800 a 4000 DPI", "Cliques silenciosos", "Bateria recarregável USB-C"),
            imageRes = R.drawable.img_cat_accessories,
            icon = Icons.Rounded.Mouse,
            badgeLabel = "Ergonomia"
        ),
        Product(
            id = 14,
            sku = "QA-AC-014",
            name = "Suporte Articulado Alumínio para Notebook",
            category = ProductCategory.ACESSORIOS,
            price = 149.00,
            rating = 4.9,
            reviewCount = 340,
            shortDescription = "Dissipação térmica aberta e 6 níveis de altura.",
            fullDescription = "Suporte dobrável em liga de alumínio escovado com pads de silicone antiderrapantes. Suporta notebooks de 11 a 17 polegadas com estabilidade firme.",
            specs = listOf("Liga de Alumínio CNC", "Suporta até 10kg", "Acompanha bolsa de transporte"),
            imageRes = R.drawable.img_cat_accessories,
            icon = Icons.Rounded.LaptopMac
        ),
        Product(
            id = 15,
            sku = "QA-AC-015",
            name = "Hub USB-C 8-em-1 Gigabit & HDMI 4K",
            category = ProductCategory.ACESSORIOS,
            price = 259.90,
            rating = 4.8,
            reviewCount = 189,
            shortDescription = "Power Delivery 100W, Ethernet e leitor SD/TF.",
            fullDescription = "Expanda as portas do seu notebook ou tablet de testes com transferência de 5Gbps, saída HDMI 4K@60Hz e porta Ethernet RJ45 para testes com rede cabeada.",
            specs = listOf("HDMI 4K 60Hz + RJ45 1Gbps", "Carregamento PD 100W", "3x USB-A 3.0 + SD/MicroSD"),
            imageRes = R.drawable.img_cat_accessories,
            icon = Icons.Rounded.Usb
        ),
        Product(
            id = 16,
            sku = "QA-AC-016",
            name = "Cabo USB-C Trançado 100W (2 metros)",
            category = ProductCategory.ACESSORIOS,
            price = 59.90,
            rating = 4.9,
            reviewCount = 512,
            shortDescription = "Transferência de dados estável para ADB e debug.",
            fullDescription = "Cabo reforçado em nylon trançado com conectores em alumínio e blindagem dupla. Garante conexão ADB estável sem quedas durante execuções prolongadas no Appium.",
            specs = listOf("Comprimento 2,0 metros", "Suporta até 100W (20V/5A)", "Blindagem contra interferência"),
            imageRes = R.drawable.img_cat_accessories,
            icon = Icons.Rounded.Cable
        ),
        Product(
            id = 17,
            sku = "QA-AC-017",
            name = "Power Bank 20.000mAh 65W PD",
            category = ProductCategory.ACESSORIOS,
            price = 289.00,
            rating = 4.8,
            reviewCount = 153,
            shortDescription = "Carrega notebooks e múltiplos smartphones de teste.",
            fullDescription = "Bateria portátil de alta capacidade com visor digital de porcentagem exata, duas saídas USB-C Power Delivery e uma USB-A Quick Charge para manter seu device lab sempre ligado.",
            specs = listOf("Capacidade real 20.000mAh", "Saída máxima 65W", "Display LED numérico"),
            imageRes = R.drawable.img_cat_accessories,
            icon = Icons.Rounded.BatteryChargingFull
        ),
        Product(
            id = 18,
            sku = "QA-AC-018",
            name = "SSD Externo NVMe 1TB Bolso",
            category = ProductCategory.ACESSORIOS,
            price = 499.00,
            rating = 4.9,
            reviewCount = 204,
            shortDescription = "Leitura até 1050MB/s para imagens de emuladores.",
            fullDescription = "Armazenamento ultrarrápido em chassi metálico resistente a impactos. Perfeito para guardar snapshots de AVDs, builds APK/AAB e gravações de vídeo de execuções de teste.",
            specs = listOf("USB 3.2 Gen 2 (10Gbps)", "Corpo metálico dissipador", "Inclui cabos USB-C e USB-A"),
            imageRes = R.drawable.img_cat_accessories,
            icon = Icons.Rounded.Storage
        )
    )
}

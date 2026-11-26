<div align="center">

<img src="docs/assets/numpad-icon.png" alt="NumPad Logo" width="104" />

# ⌨️ NumPad

### El teclado numérico que se adapta a tu mano — **no al revés**

**¿Cansado de teclas minúsculas que te hacen fallar un dígito o teclados rígidos que tapan la mitad de la pantalla cuando no quieres?**  
**NumPad** es un teclado numérico nativo para Android (`InputMethodService`) construido con **Jetpack Compose y Material 3** que te da control total en vivo: desliza la barra superior y ajusta su altura al milímetro, **desde un 28% ultracompacto hasta un 75% gigante**, con animaciones elásticas y una experiencia táctil de primer nivel.

<br/>

[![Descargar APK Lista](https://img.shields.io/badge/📲_Descargar_APK_Lista-v1.0.0_(12.2_MB)-2563EB?style=for-the-badge)](https://github.com/Memorysinc/numpad/releases/latest/download/NumPad-v1.0.0.apk)
![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B_(API_24--36)-10B981?style=for-the-badge&logo=android&logoColor=white)
![Kotlin + Compose](https://img.shields.io/badge/Kotlin-Jetpack_Compose_%2B_M3-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Teclado del Sistema](https://img.shields.io/badge/IME-Teclado_del_Sistema-0EA5E9?style=for-the-badge)
![100% Offline](https://img.shields.io/badge/100%25_Offline-Sin_Anuncios-F59E0B?style=for-the-badge)
![Licencia MIT](https://img.shields.io/badge/Licencia-MIT-181C24?style=for-the-badge)

</div>

---

## 📲 Descarga Directa — 1 APK Listo para Ejecutar (¡Sin Compilar Nada!)

Olvídate de instalar Android Studio, configurar SDKs ni compilar código fuente. Descarga la **APK Release firmada y universal** e instálala en segundos en cualquier teléfono o tablet Android:

> ### 👉 [**Descargar `NumPad-v1.0.0.apk` (APK lista para instalar · 12.2 MB)**](https://github.com/Memorysinc/numpad/releases/latest/download/NumPad-v1.0.0.apk)
> *Respaldo directo dentro del repositorio: [`releases/NumPad-v1.0.0.apk`](releases/NumPad-v1.0.0.apk) · Compatible con **Android 7.0 (API 24)** hasta **Android 16 (API 36)**.*

### ⚡ Empieza en 3 pasos
1. **Instala** `NumPad-v1.0.0.apk` en tu Android *(acepta "Instalar apps desconocidas" si el sistema lo pide)*.
2. **Abre NumPad** y toca el botón superior **Activar** → habilítalo en la lista de teclados y selecciónalo como tu teclado activo.
3. **Ajusta tu altura ideal** arrastrando la barra superior del teclado en cualquier app o eligiendo un preset (`35%`, `50%`, `65%`, `75%`).

---

## 🔥 ¿Por qué NumPad se siente tan diferente?

- **📏 Altura libre en vivo (`28%` a `75%`)**: pasa de ocuparte menos de un tercio de la pantalla (para ver facturas, chats o montos arriba) a ocupar tres cuartos con teclas enormes y cómodas para usar con una sola mano o en mostrador.
- **🎯 Guía visual del 50% + HUD flotante**: al deslizar la barra central con física *Spring*, una línea discontinua te marca exactamente la mitad de pantalla (`50%`) y una etiqueta flotante te muestra en vivo si estás en **Menos de la mitad**, **Mitad de pantalla** o **Más de la mitad**.
- **⌨️ Teclado nativo real del sistema (`IME`)**: úsalo en **WhatsApp, apps bancarias, planillas, POS, calculadoras o navegadores**. Nunca entra en modo pantalla completa invasivo (`onEvaluateFullscreenMode = false`) y trae botón de cambio rápido de teclado (`🌐`) más ajuste fino **`- / +`** (`±5%`) directo en la barra superior.
- **🔘 Teclas circulares táctiles autoescalables**: los círculos, dígitos y subtítulos recalculan su proporción automáticamente según el tamaño que elijas, con respuesta háptica suave, borrado continuo al mantener pulsado `⌫` y pulsación larga en **`0`** para escribir **`+`**.
- **📞 Modo Teléfono y 💰 Modo Decimal**: cambia al instante la fila inferior entre **`* / #`** (ideal para marcar o códigos USSD) y **`. / ,`** (ideal para precios, montos e importes), y muestra u oculta las letras clásicas **`ABC · DEF`**.
- **🌗 Tema Claro Porcelana, Oscuro Obsidiana y Sistema**: diseñado para verse nítido tanto bajo sol intenso como de noche, guardando tus preferencias en `DataStore` local.
- **🔒 Privacidad real**: cero anuncios, cero telemetría, cero permisos invasivos y funcionamiento **100% offline**.

---

## 📸 Galería Visual — Míralo en Acción

### 📏 Tú eliges el tamaño: de compacto (35%) a gigante (75%)

<table>
  <tr>
    <td align="center"><b>Compacto (35%)</b><br/><sub>Menos de la mitad de pantalla</sub><br/><img src="docs/screenshots/02_compacto_35.png" width="230" alt="NumPad Compacto 35%"/></td>
    <td align="center"><b>Equilibrado (50%)</b><br/><sub>Justo en la mitad de pantalla</sub><br/><img src="docs/screenshots/01_inicio_claro_50.png" width="230" alt="NumPad Mitad 50%"/></td>
    <td align="center"><b>Expandido (75%)</b><br/><sub>Teclas grandes · Más de la mitad</sub><br/><img src="docs/screenshots/03_expandido_75.png" width="230" alt="NumPad Expandido 75%"/></td>
  </tr>
</table>

### 🎨 Modo Oscuro, Estilo Decimal Minimalista y Personalización

<table>
  <tr>
    <td align="center"><b>Modo Oscuro Obsidiana</b><br/><sub>Alto contraste para uso nocturno</sub><br/><img src="docs/screenshots/04_modo_oscuro.png" width="230" alt="NumPad Modo Oscuro"/></td>
    <td align="center"><b>Modo Decimal Minimalista</b><br/><sub>Teclas . / , sin subtítulos ABC</sub><br/><img src="docs/screenshots/05_modo_decimal_minimal.png" width="230" alt="NumPad Modo Decimal Minimalista"/></td>
    <td align="center"><b>Panel de Personalización</b><br/><sub>Control fino 28%–75%, fila y tema</sub><br/><img src="docs/screenshots/06_personalizar.png" width="230" alt="Panel Personalizar Teclado"/></td>
  </tr>
</table>

### ⌨️ Activación en 2 Pasos y Teclado del Sistema en Vivo

<table>
  <tr>
    <td align="center"><b>Guía de Activación en 2 Pasos</b><br/><sub>Verificación en vivo de estado activo</sub><br/><img src="docs/screenshots/07_activar_sistema.png" width="250" alt="Activación del Teclado del Sistema"/></td>
    <td align="center"><b>Teclado del Sistema (`IME`) en Acción</b><br/><sub>Con cambio rápido 🌐 y ajuste − / +</sub><br/><img src="docs/screenshots/08_teclado_sistema_ime.png" width="250" alt="Teclado del Sistema IME"/></td>
  </tr>
</table>

---

## ⚡ Gestos y Funciones Rápidas

| Control / Gesto | Qué hace |
| :--- | :--- |
| **Deslizar barra central (`──`)** | Ajusta la altura del teclado en tiempo real entre **28%** y **75%** |
| **Presets `35%` · `50%` · `65%` · `75%`** | Salta al instante a tamaños predefinidos con transición suave |
| **Botones `-` y `+` (en modo IME)** | Sube o baja la altura de **5% en 5%** sin salir de la app donde escribes |
| **Mantener pulsado `0`** | Inserta el signo **`+`** para códigos internacionales o marcación |
| **Mantener pulsado `⌫`** | Borrado rápido continuo de dígitos |
| **Botón `🌐` (en modo IME)** | Alterna al instante entre **NumPad** y tu teclado completo habitual |

---

<details>
<summary><b>🛠️ Compilar desde código fuente (para desarrolladores)</b></summary>

### Requisitos
- **JDK 17** *(o JDK 21 si ejecutas las pruebas unitarias Robolectric con `@Config(sdk = [36])`)*
- **Android SDK** (`compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`)

```bash
# Compilar APK Debug
./gradlew assembleDebug

# Compilar APK Release (usa keystore.properties o variables KEYSTORE_PATH/STORE_PASSWORD/KEY_ALIAS/KEY_PASSWORD si deseas firma personalizada)
./gradlew assembleRelease

# Ejecutar pruebas unitarias (requiere JDK 21 para el sandbox de Robolectric API 36)
./gradlew testDebugUnitTest
```

### Estructura del proyecto

```text
├── app/src/main/java/com/example/
│   ├── MainActivity.kt                    # Pantalla principal, edge-to-edge y acceso a ajustes IME
│   ├── data/KeyboardPreferences.kt        # Persistencia local en Jetpack DataStore
│   ├── ime/NumericKeyboardImeService.kt   # Servicio nativo InputMethodService (IME del sistema)
│   └── ui/
│       ├── NumPadScreen.kt                # Vista previa interactiva, guía del 50% y presets
│       ├── NumPadViewModel.kt             # Estado UI y detección en vivo del IME activo
│       ├── components/NumericKeypad.kt    # Teclado circular autoescalable y barra arrastrable
│       ├── components/SettingsSheets.kt   # Hojas modales de personalización y activación
│       └── theme/                         # Paletas Porcelana Claro / Obsidiana Oscuro y tipografía
├── docs/screenshots/                      # Galería real capturada en emulador Android
└── releases/NumPad-v1.0.0.apk             # APK Release firmada lista para instalar
```

</details>

---

## 📄 Licencia

Distribuido bajo la licencia [**MIT**](LICENSE).  
Úsalo, compártelo y adáptalo libremente.

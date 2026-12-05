# michiando

Una app Android tonta y de un solo propósito: **atrapar gatos callejeros**.

Caminas, ves un michi, eliges una silueta (carita, sentado, pancito, paseando, asomado, de espalda, ovillo) que funciona como visor de la cámara, la alineas con el gato y disparas. El gato queda recortado como sticker riso, recibe un nombre generado (con apellido de la calle donde lo encontraste) y se va a vivir a tu jardín, donde pasea, duerme y maúlla si lo tocas.

- **jardín** — tus gatos paseando en un jardín dibujado a mano
- **álbum** — la librería de michis: fichas con fotos, lugar y notas
- **mapa** — dónde vive cada uno (OpenStreetMap)
- **ficha del michi** — carnet, notas, fotos (cámara o subidas desde la galería), mapa de avistamientos
- detección de gatos en vivo en el visor (ML Kit, offline): la silueta se pone verde cuando ve un michi

Todo queda en el teléfono. Sin cuentas, sin nube.

## Instalar

Cada push a `main` compila el APK en GitHub Actions y publica un release:
**Releases → el más reciente → `michiando-v0.1.N.apk`**.

Los builds se firman siempre con la misma llave (`keystore/`, llave de hobby, commiteada a propósito), así que cada versión nueva se instala encima de la anterior sin perder tus gatos.

## Stack

Kotlin · Jetpack Compose · CameraX · ML Kit image labeling · Play Services location · osmdroid. Sin backend.

```
app/src/main/java/cl/pose/michiando/
  art/      siluetas, trazo "a mano", stickers riso, fondo del jardín
  data/     repositorio (JSON + archivos), nombres, ubicación, imágenes
  ui/       tema, componentes, navegación, pantallas
```

Los dibujos de `res/drawable-nodpi/draw_*.png` vienen de la tarjeta dibujada a mano por Lucas. Fuentes: Courier Prime y Covered By Your Grace (OFL, ver `licenses/`).

La versión anterior (Expo/React Native) sigue en el historial de git (commit `46164e6`).

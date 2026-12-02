<!-- credits:start -->
> **Credits & license.** Port and maintenance by [JackStar6677-1](https://github.com/JackStar6677-1) and [DrakesCraft Labs](https://github.com/SlimefunNewHorizons). Original authors: JackStar (plugin.yml). Upstream license: **All Rights Reserved (Source-Available)** (see [LICENSE](LICENSE)). Details: [docs/UPSTREAM_ATTRIBUTION.md](docs/UPSTREAM_ATTRIBUTION.md) · Policy: [Rights & Attribution](https://github.com/SlimefunNewHorizons/.github/blob/main/RIGHTS_AND_ATTRIBUTION.md). Independent community project, not affiliated with or endorsed by the original authors or the official Slimefun team.
>
> **Créditos y licencia.** Port y mantenimiento por [JackStar6677-1](https://github.com/JackStar6677-1) y [DrakesCraft Labs](https://github.com/SlimefunNewHorizons). Autores originales: JackStar (plugin.yml). Licencia original: **All Rights Reserved (Source-Available)**. Detalle en [docs/UPSTREAM_ATTRIBUTION.md](docs/UPSTREAM_ATTRIBUTION.md).
<!-- credits:end -->

> **Branches / Ramas.** `main`: Paper/Purpur 1.21.11 (Java 21). `port-26x`: Paper/Purpur 26.x (production: Purpur 26.2, Java 25). If another section of this README says otherwise, this note prevails. / Si otra seccion de este README dice otra cosa, prevalece esta nota.

<p align="center">
  <img src="https://raw.githubusercontent.com/SlimefunNewHorizons/DrakesCrates/master/banner.svg" width="100%" alt="DRAKES CRATES animated banner" />
</p>

# DrakesCrates

> ### 🏰 ¡Únete a la Comunidad Oficial de DrakesCraft!
> 
> * 🎮 **IP del Servidor**: `mc.drakescraft.cl` *(Java 1.21.11 & Bedrock)*
> * 💬 **Discord Oficial**: [discord.gg/drakescraft](https://discord.gg/rv3vtXZTk7)
> * 🌐 **Web & Guía**: [web.drakescraft.cl](https://web.drakescraft.cl) — 🛒 **Tienda**: [web.drakescraft.cl/store](https://web.drakescraft.cl/store.html)
> 
> *¡Juega con este addon y más de 80 expansiones optimizadas en vivo en nuestra network de supervivencia técnica!*

---

Plugin de crates extraido desde el modulo `drakescrates` del antiguo `DrakesCore`.

## Objetivo
Gestionar cajas de premios con llaves fisicas, ruleta visual y edicion de probabilidades sin tocar YAML manualmente.

## Que hace hoy
- Comando admin: `/drakescrates givekey|editor|reload`.
- Apertura de crates por bloque registrado en `crates.yml`.
- Animacion tipo ruleta antes de entregar premio.
- Editor GUI para ajustar `chance` por reward.
- Preview pasivo al click izquierdo en el bloque de crate.
- PlaceholderAPI: `%drakescrates_keys_physical%`.
- PlaceholderAPI por llave: `%drakescrates_keys_<key_id>%` (ej: `%drakescrates_keys_basic_key%`).
- Recarga runtime de `crates.yml` y `crates-settings.yml` con `/drakescrates reload`.

## Architecture heredada del Core
- `application/`: casos de uso y repositorio.
- `domain/`: `Crate`, `Reward`, `Key`, `OpenResult`.
- `infrastructure/`: parser YAML y settings.
- `presentation/`: comandos, listeners, editor, animacion.

## Configuracion
- `src/main/resources/crates.yml`
- `src/main/resources/crates-settings.yml`

## Dependencias
- Paper 1.20.6
- Java 21
- PlaceholderAPI (opcional)

## Pendiente real
- Reportes/export de configuracion para auditoria de economia.

---

## 📄 License & Intellectual Property

Copyright © 2026 [**JackStar6677-1**](https://github.com/JackStar6677-1) · [**DrakesCraft Labs**](https://github.com/SlimefunNewHorizons). All Rights Reserved.

This software is **Source-Available** for public inspection and technical audit. Redistribution, commercial repackaging, or unauthorized derivative distribution without explicit written permission from the author is strictly prohibited.

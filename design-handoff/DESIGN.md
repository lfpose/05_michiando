# Michiando — Lo-Fi Tactile Design System

## Aesthetic Direction
Michiando is a cozy, hand-drawn, lo-fi neighborhood cat journal ("libreta de michis callejeros").
The UI should feel like an authentic ink-on-paper notebook with Polaroids and risograph stamps—**never** like a glossy SaaS template, and **never** overcrowded with excessive doodles.

### Core Principles
1. **Subtle ruggedness, not clutter:** Use lightly uneven, hand-inked borders (`1.5px`) and hard offset ink shadows instead of blurry Material/iOS drop shadows. Keep decorative elements restrained.
2. **Tactile buttons & navigation:** Buttons, toggles, and the floating bottom navigation bar should feel like hand-inked pills and rubber stamps (see `references/mockup-jardin-refined.png`).
3. **Tighter hierarchy, less dead space:** Compress generous whitespace inside cards and between sections so every screen feels intentional and compact like a field journal.
4. **Strict lowercase:** All UI headings, navigation items, tags, labels, dates, and metadata remain lowercase.

---

## Color Tokens

| Token | Hex | Usage |
| :--- | :--- | :--- |
| `--bg-paper` | `#F3EFE4` | Global app canvas background |
| `--bg-icon` | `#f7edd1` | App icon / Android adaptive icon background |
| `--surface-card` | `#FAF7F0` | Cards (`carnet de michi`, `notas`, album cards, bottom nav bar) |
| `--ink-primary` | `#1A1A18` | Primary text, borders, active pills, camera FAB |
| `--ink-muted` | `#6E6A60` | Secondary labels (`visto en`, `desde`, inactive nav items) |
| `--ink-hairline` | `#D8D1C2` | Dotted dividers inside ID cards and subtle rules |
| `--accent-lime` | `#D9E88C` | Highlighter accent (`2 michis` badge, map pin) |
| `--riso-pink` | `#D85A6A` | Risograph stamp tint |
| `--riso-blue` | `#2E4A9E` | Risograph stamp tint |

---

## Typography
- **Display / Headings** (`michiando`, `álbum`, `fotos`, `dónde vive`, cat names): Handwritten / marker script font, lowercase, tight tracking.
- **Body / Metadata / Nav** (`carnet de michi`, `jardín`, `álbum`, `mapa`, notes, dates): Typewriter / monospace font, lowercase.
- **Hierarchy tightening:**
  - Card titles: bold monospace (`13px–14px`), `margin-bottom: 8px`.
  - Key-value rows (`carnet de michi`): `13px`, `line-height: 1.45`, dotted bottom border (`1px dotted var(--ink-hairline)`) between rows.
  - Cat names in Album & Profile: `24px–28px` handwritten script, tight line-height (`1.1`).

---

## Borders, Shadows & Textures
- **Paper grain:** Overlay `assets/paper-noise-pattern.png` (repeated) or `assets/paper-grain.svg` across the root container at low opacity (`0.04–0.07`, `pointer-events: none`) so surfaces feel like warm recycled paper rather than flat beige.
- **Subtle rugged borders:**
  - Replace smooth `border: none` + soft blurred `box-shadow` cards with `1.5px solid #1A1A18` and an organic, slightly asymmetric radius (e.g. `border-radius: 14px 12px 15px 11px / 12px 15px 11px 14px` on web, or subtle hand-drawn SVG border frames where supported).
  - Keep wobble **subtle**—barely noticeable at a glance, just enough to break clinical digital perfection.
- **Shadows:**
  - Replace blurred drop shadows with crisp, hard-offset ink shadows: `2px 2px 0px rgba(26, 26, 24, 0.14)` for cards and `2px 3px 0px rgba(26, 26, 24, 0.22)` for interactive buttons and Polaroids.
- **Buttons & Floating Bottom Nav:**
  - Floating bottom bar: `#FAF7F0` fill, `1.5px solid #1A1A18` subtle organic border, hard offset shadow.
  - Active tab (`jardín` / `álbum` / `mapa`) & primary camera button: `#1A1A18` ink fill with `#FAF7F0` text/icon, slightly organic pill shape (reference `references/mockup-jardin-refined.png`).
  - Secondary icon buttons (back, trash, gallery, edit): `#FAF7F0` fill, `1.5px solid #1A1A18`, hard `1.5px 1.5px 0` shadow, tactile press state (translate `1px, 1px`, shadow `0`).

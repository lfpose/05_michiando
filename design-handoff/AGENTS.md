# Coding Agent Handoff — Michiando Visual & UI Refinement

You are updating the **michiando** mobile app with a new app icon and a cohesive, restrained lo-fi / hand-drawn UI refinement.

Read `DESIGN.md` first for all color tokens, typography, border, shadow, and texture rules, and inspect `references/mockup-jardin-refined.png` for the exact feel of the tactile hand-inked buttons and bottom navigation bar.

---

## Task 1: Replace App Icon
- Replace the current app icon with `assets/app-icon-1024.png` (also pre-sized as `app-icon-512.png` and `app-icon-192.png`).
- If the project uses Android Adaptive Icons:
  - Foreground layer: `assets/app-icon-foreground.png`
  - Background color: `#f7edd1`
- Regenerate all platform icon sizes (Android `mipmap-*`, iOS `AppIcon.appiconset`, or Expo/Capacitor/Flutter icon config) so no old green cat icon remains.

---

## Task 2: Global Theme, Paper Texture & Tactile Controls
1. **Paper grain layer:** Add a non-interactive global paper grain overlay using `assets/paper-noise-pattern.png` or `assets/paper-grain.svg` over `#F3EFE4`.
2. **Subtle rugged containers:** Update shared Card, Pill, and Button components to use `1.5px solid #1A1A18` borders with subtle organic corner radii and hard offset ink shadows (`2px 2px 0 rgba(26,26,24,0.14)`). Remove soft blurred drop shadows.
3. **Tactile buttons & bottom nav bar:** Restyle the floating bottom navigation bar (`jardín`, `álbum`, `mapa`, camera FAB) and circular action buttons (back, delete, edit, gallery, camera) to match the hand-inked look in `references/mockup-jardin-refined.png`. Add a crisp pressed state (shift `1px` down-right and collapse offset shadow).
4. **Strict lowercase:** Audit all labels, headings, dates, and UI strings to ensure consistent lowercase.

---

## Task 3: Screen-by-Screen Refinements

### A. Álbum (Priority — Fix Dead Space & Card Hierarchy)
- **Problem:** Current cat cards have excessive empty whitespace below the title and to the right of the small Polaroid photo.
- **Fix:**
  - Switch each album card to a compact horizontal/split layout:
    - **Left:** Slightly larger tilted Polaroid thumbnail (`-2deg` or `+1.5deg` subtle alternation) with a `1px solid #1A1A18` thin ink frame and hard offset shadow.
    - **Right:** Date (`5 dic`), cat name in handwritten script, location + recency (`coventry, ñuñoa · hoy`), and short note (`vive en un colegio junto a su hermana`) stacked tightly.
    - **Top-right corner:** Keep the risograph cat stamp overlapping or tucked cleanly into the corner.
  - Reduce internal card padding and vertical gap between cards so more entries are visible without scrolling.

### B. Carnet de Michi / Cat Profile (Priority — Compact Field-Journal Layout)
- **Problem:** Too much vertical whitespace around the top cat sticker and `riso / foto` toggle; `carnet de michi` and `notas` look like generic floating white boxes.
- **Fix:**
  - Tighten vertical spacing between the top nav bar, cat sticker avatar, `riso / foto` toggle, and cat name.
  - Style the `carnet de michi` block like a real tactile paper ID card: `1.5px solid #1A1A18` subtle rugged border, `#FAF7F0` fill, compact key-value rows separated by `1px dotted #D8D1C2` hairlines, aligned columns.
  - Apply the same tactile card treatment to `notas` with reduced outer margins.
  - Keep the Polaroid style in `fotos` with a crisper ink border and hard offset shadow.
  - Frame the `dónde vive` map container with a `1.5px solid #1A1A18` subtle rugged border and hard offset shadow so it feels pasted into the notebook.

### C. Jardín / Home (Restrained Cleanup)
- **Important constraint:** Do **not** overcrowd the garden with extra paw prints, sparkles, or dense doodles—the user explicitly dislikes a busy garden.
- **Fix:**
  - Keep the existing minimal garden elements (fence, pond, sparse grass/flowers, cat stickers).
  - Tighten header spacing (`michiando` + `2 michis` lime highlight badge) and bring the fence slightly closer to the header.
  - Apply the new tactile hand-inked floating bottom navigation bar from Task 2.

---

## Verification Checklist
- [ ] New winking cat Polaroid icon appears cleanly in circular/squircle launcher crops with no clipping.
- [ ] All cards use subtle `1.5px` ink borders and hard offset shadows (no blurry shadows).
- [ ] Paper grain texture is subtle and never harms text contrast.
- [ ] Álbum cards have minimal wasted whitespace and clear visual hierarchy.
- [ ] Carnet de Michi feels compact and notebook-like.
- [ ] Jardín remains clean and uncluttered.
- [ ] Every UI string is lowercase.

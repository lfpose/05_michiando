// Builds the 3d garden assets the app loads from app/src/main/assets/garden/.
//
//   cd tools/garden && bun install && bun run build.ts
//
// Sources (all CC0, see tools/garden/src/LICENSES.md):
//   - Kenney Nature Kit + Food Kit props (kenney.nl)
//   - Vuena "Free Low-Poly Animals" rigged cat (github.com/Vuena/free-low-poly-animals-cc0)
//
// Outputs:
//   garden.glb   one static diorama (ground slab, fence, trees, pond, bowl...) recoloured to the app palette
//   cat.glb      the rigged cat, mobile LOD only, small textures. Each caught cat gets its own fur texture at runtime.
//   cat_albedo.png  the neutral (orange) fur texture the app recolours per cat
//   garden.json  walk bounds + obstacles, so the cats in the app avoid the props
import { Document, NodeIO, type Node, type Material, type Mesh } from "@gltf-transform/core";
import { ALL_EXTENSIONS } from "@gltf-transform/extensions";
import { mergeDocuments, flatten, join, dedup, prune, weld } from "@gltf-transform/functions";
import { $ } from "bun";

const SRC = `${import.meta.dir}/src`;
const OUT = `${import.meta.dir}/../../app/src/main/assets/garden`;
const io = new NodeIO().registerExtensions(ALL_EXTENSIONS);

// --- palette (sRGB hex from ui/Theme.kt + GardenArt.kt) -----------------------
const srgb = (hex: number): [number, number, number, number] => {
  const c = [(hex >> 16) & 255, (hex >> 8) & 255, hex & 255].map((v) => {
    const s = v / 255;
    return s <= 0.04045 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
  });
  return [c[0], c[1], c[2], 1];
};
const RECOLOR: Record<string, number> = {
  grass: 0x9dbb6a,
  leafsGreen: 0x7fa05a,
  leafsDark: 0x5e7f45,
  wood: 0xe0b486,
  woodDark: 0xb98556,
  woodBark: 0xa8714a,
  woodBarkDark: 0x8f5e3e,
  woodInner: 0xebd3b0,
  stone: 0xe2d8c6,
  stoneDark: 0xc9bca5,
  colorRed: 0xd85a6a,
  colorYellow: 0xf6c930,
  colorPurple: 0xf4b997,
  dirt: 0xc99a6e,
  _defaultMat: 0xfaf7f0,
};

// --- layout ------------------------------------------------------------------
// x right, z towards the camera, y up. 1 unit = 1 m. The cat is ~0.56 m long.
const W = 3.8; // slab width (x)
const D = 5.4; // slab depth (z)
const H = 0.35; // slab thickness
const K = 2; // Kenney nature props are tiny next to the cat; scale them up

type Prop = { file: string; x: number; z: number; rot?: number; s?: number; r?: number };
const props: Prop[] = [];
const P = (file: string, x: number, z: number, rot = 0, s = K, r = 0) => props.push({ file, x, z, rot, s, r });

// back fence: 0.5 m-ish pieces (fence_simple is 1 unit wide, scaled K)
for (let i = 0; i < 2; i++) P("fence_simple", -0.95 + i * 1.9, -D / 2 + 0.95, 0, 1.9 / 1, 0);
// side fences on the back half
P("fence_simple", -W / 2 + 0.95, -D / 2 + 1.9, Math.PI / 2, 1.9, 0);
P("fence_simple", W / 2 - 0.95, -D / 2 + 1.9, -Math.PI / 2, 1.9, 0);

// trees in the back corners (they also hide the slab edge)
P("tree_oak", -1.45, -2.3, 0.3, 1.7, 0.55);
P("tree_default", 1.5, -2.25, 1.1, 1.45, 0.5);

// food corner, back right
P("bowl", 1.05, -1.25, 0.2, 0.55, 0.22);
P("fish", 1.42, -1.05, 1.2, 0.45, 0);

// pond, front left (drawn as its own mesh below) + lilies and rocks around it
const pond = { x: -0.85, z: 1.25, rx: 0.85, rz: 0.6 };
P("lily_large", pond.x - 0.25, pond.z - 0.05, 0.4, 1.4, 0);
P("lily_small", pond.x + 0.3, pond.z + 0.18, 1.3, 1.4, 0);
P("rock_smallA", pond.x + 0.82, pond.z - 0.32, 0.5, 1.3, 0.2);
P("rock_smallA", pond.x - 0.7, pond.z + 0.55, 2.0, 1.0, 0.15);

// bushes and flowers along the edges
P("plant_bushLarge", -1.55, -1.2, 0.2, K, 0.3);
P("plant_bush", 1.6, 0.2, 0.9, K, 0.3);
P("plant_bushSmall", 1.55, 2.3, 0.4, K, 0.28);
P("flower_redA", -1.6, -0.45, 0, K, 0.1);
P("flower_yellowA", -1.45, -0.2, 1.2, K, 0.1);
P("flower_purpleA", -1.62, 0.05, 2.4, K, 0.1);
P("flower_redB", 1.62, 1.0, 0.7, K, 0.1);
P("flower_redA", 0.55, 2.5, 1.9, K, 0.1);
P("grass_large", -0.15, -1.9, 0, K, 0);
P("mushroom_redGroup", -1.05, -1.75, 0.6, K, 0.12);

// a stump and a log to nap on, stepping stones from the front edge
P("stump_round", 1.35, -0.55, 0.2, 1.6, 0.25);
P("log", -0.15, -1.45, Math.PI / 2 + 0.15, 1.6, 0.3);
P("plant_bush", -1.55, 2.05, 0.3, K, 0.3);
P("path_stone", 0.35, 2.2, 0.15, 1.1, 0);
P("path_stone", 0.15, 1.45, -0.2, 1.0, 0);

// --- helpers -----------------------------------------------------------------
const quatY = (a: number): [number, number, number, number] => [0, Math.sin(a / 2), 0, Math.cos(a / 2)];

function material(doc: Document, name: string, hex: number, rough = 0.95): Material {
  return doc.createMaterial(name).setBaseColorFactor(srgb(hex)).setMetallicFactor(0).setRoughnessFactor(rough);
}

/** Rounded-rectangle slab: grass top, dirt sides. */
function slab(doc: Document, top: Material, side: Material): Mesh {
  const buf = doc.getRoot().listBuffers()[0];
  const R = 0.45;
  const N = 8;
  const ring: [number, number][] = [];
  const corners: [number, number, number][] = [
    [W / 2 - R, D / 2 - R, 0],
    [-W / 2 + R, D / 2 - R, Math.PI / 2],
    [-W / 2 + R, -D / 2 + R, Math.PI],
    [W / 2 - R, -D / 2 + R, (3 * Math.PI) / 2],
  ];
  for (const [cx, cz, a0] of corners) {
    for (let i = 0; i <= N; i++) {
      const a = a0 + (i / N) * (Math.PI / 2);
      ring.push([cx + R * Math.cos(a), cz + R * Math.sin(a)]);
    }
  }
  // top (fan)
  const tp: number[] = [0, 0, 0];
  const tn: number[] = [0, 1, 0];
  for (const [x, z] of ring) tp.push(x, 0, z), tn.push(0, 1, 0);
  const ti: number[] = [];
  for (let i = 0; i < ring.length; i++) ti.push(0, 1 + ((i + 1) % ring.length), 1 + i);
  // sides
  const sp: number[] = [];
  const sn: number[] = [];
  const si: number[] = [];
  for (let i = 0; i < ring.length; i++) {
    const [x0, z0] = ring[i];
    const [x1, z1] = ring[(i + 1) % ring.length];
    const nx = z1 - z0;
    const nz = -(x1 - x0);
    const l = Math.hypot(nx, nz);
    const b = sp.length / 3;
    sp.push(x0, 0, z0, x1, 0, z1, x1, -H, z1, x0, -H, z0);
    for (let k = 0; k < 4; k++) sn.push(-nx / l, 0, -nz / l);
    si.push(b, b + 2, b + 1, b, b + 3, b + 2);
  }
  const prim = (p: number[], n: number[], idx: number[], m: Material) =>
    doc
      .createPrimitive()
      .setAttribute("POSITION", doc.createAccessor().setType("VEC3").setArray(new Float32Array(p)).setBuffer(buf))
      .setAttribute("NORMAL", doc.createAccessor().setType("VEC3").setArray(new Float32Array(n)).setBuffer(buf))
      .setIndices(doc.createAccessor().setType("SCALAR").setArray(new Uint16Array(idx)).setBuffer(buf))
      .setMaterial(m);
  // side normals: fix orientation (outward)
  for (let i = 0; i < sn.length; i += 3) {
    sn[i] = -sn[i];
    sn[i + 2] = -sn[i + 2];
  }
  return doc.createMesh("slab").addPrimitive(prim(tp, tn, ti, top)).addPrimitive(prim(sp, sn, si, side));
}

function ellipse(doc: Document, rx: number, rz: number, y: number, m: Material, name: string): Mesh {
  const buf = doc.getRoot().listBuffers()[0];
  const N = 40;
  const p = [0, y, 0];
  const n = [0, 1, 0];
  const idx: number[] = [];
  for (let i = 0; i < N; i++) {
    const a = (i / N) * Math.PI * 2;
    // slightly wobbly, hand-drawn
    const w = 1 + 0.05 * Math.sin(a * 3 + 0.7) + 0.03 * Math.sin(a * 5);
    p.push(rx * w * Math.cos(a), y, rz * w * Math.sin(a));
    n.push(0, 1, 0);
    idx.push(0, 1 + ((i + 1) % N), 1 + i);
  }
  return doc.createMesh(name).addPrimitive(
    doc
      .createPrimitive()
      .setAttribute("POSITION", doc.createAccessor().setType("VEC3").setArray(new Float32Array(p)).setBuffer(buf))
      .setAttribute("NORMAL", doc.createAccessor().setType("VEC3").setArray(new Float32Array(n)).setBuffer(buf))
      .setIndices(doc.createAccessor().setType("SCALAR").setArray(new Uint16Array(idx)).setBuffer(buf))
      .setMaterial(m),
  );
}

// --- garden.glb --------------------------------------------------------------
async function buildGarden() {
  const doc = new Document();
  doc.createBuffer();
  const scene = doc.createScene("garden");
  doc.getRoot().setDefaultScene(scene);
  const root = doc.createNode("garden");
  scene.addChild(root);

  const grassTop = material(doc, "slabTop", 0xb7cc8a);
  const dirt = material(doc, "slabSide", 0xc9a47a);
  root.addChild(doc.createNode("slab").setMesh(slab(doc, grassTop, dirt)));
  const water = material(doc, "pondWater", 0x8fa8d8, 0.35);
  const rim = material(doc, "pondRim", 0x7c9a54);
  const pondNode = doc.createNode("pond").setTranslation([pond.x, 0, pond.z]);
  pondNode.addChild(doc.createNode("pondRim").setMesh(ellipse(doc, pond.rx + 0.08, pond.rz + 0.07, 0.004, rim, "pondRim")));
  pondNode.addChild(doc.createNode("pondWater").setMesh(ellipse(doc, pond.rx, pond.rz, 0.008, water, "pondWater")));
  root.addChild(pondNode);

  for (const p of props) {
    const src = await io.read(`${SRC}/${p.file}.glb`);
    // kenney food kit uses a texture atlas; give those props flat palette colours instead
    if (p.file === "bowl" || p.file === "fish") {
      const hex = p.file === "bowl" ? 0x2e4a9e : 0xd9dfe6;
      for (const m of src.getRoot().listMaterials()) {
        m.setBaseColorTexture(null).setBaseColorFactor(srgb(hex)).setMetallicFactor(0).setRoughnessFactor(p.file === "bowl" ? 0.5 : 0.7);
      }
      for (const t of src.getRoot().listTextures()) t.dispose();
    }
    const holder = doc.createNode(p.file).setTranslation([p.x, 0, p.z]).setRotation(quatY(p.rot ?? 0)).setScale([p.s!, p.s!, p.s!]);
    const map = mergeDocuments(doc, src);
    const srcScene = src.getRoot().getDefaultScene() ?? src.getRoot().listScenes()[0];
    const merged = map.get(srcScene) as any;
    for (const child of merged.listChildren() as Node[]) holder.addChild(child);
    merged.dispose();
    root.addChild(holder);
  }
  // one buffer, recoloured, flat materials
  const bufs = doc.getRoot().listBuffers();
  for (const b of bufs.slice(1)) {
    for (const a of doc.getRoot().listAccessors()) if (a.getBuffer() === b) a.setBuffer(bufs[0]);
    b.dispose();
  }
  for (const m of doc.getRoot().listMaterials()) {
    const hex = RECOLOR[m.getName()];
    if (hex !== undefined) m.setBaseColorFactor(srgb(hex));
    m.setMetallicFactor(0);
    if (m.getRoughnessFactor() > 0.6 || m.getName() in RECOLOR) m.setRoughnessFactor(0.95);
    const unlit = m.getExtension("KHR_materials_unlit");
    if (unlit) m.setExtension("KHR_materials_unlit", null);
  }
  for (const e of doc.getRoot().listExtensionsUsed()) if (e.extensionName === "KHR_materials_unlit") e.dispose();
  // texcoords/tangents are unused once everything is flat-coloured
  for (const mesh of doc.getRoot().listMeshes())
    for (const prim of mesh.listPrimitives()) {
      if (!prim.getMaterial()?.getBaseColorTexture()) {
        prim.setAttribute("TEXCOORD_0", null);
        prim.setAttribute("TANGENT", null);
      }
    }
  await doc.transform(dedup(), flatten(), join({ keepNamed: false }), weld(), prune());
  await io.write(`${OUT}/garden.glb`, doc);

  // collision data for the walkers (circles in the xz plane)
  const obstacles = props
    .filter((p) => (p.r ?? 0) > 0)
    .map((p) => ({ x: +p.x.toFixed(3), z: +p.z.toFixed(3), r: p.r }));
  const fenceZ = -D / 2 + 0.95 + 0.25;
  await Bun.write(
    `${OUT}/garden.json`,
    JSON.stringify(
      {
        slab: { w: W, d: D, h: H },
        walk: { minX: -W / 2 + 0.35, maxX: W / 2 - 0.35, minZ: fenceZ + 0.15, maxZ: D / 2 - 0.35 },
        pond,
        bowl: { x: 1.05, z: -1.25 },
        obstacles,
      },
      null,
      2,
    ),
  );
}

// --- cat.glb -----------------------------------------------------------------
async function buildCat() {
  const doc = await io.read(`${SRC}/animal_cat.glb`);
  const root = doc.getRoot();
  // keep the mobile LOD only
  for (const n of root.listNodes()) if (n.getName() === "cat_LOD0") n.dispose();
  for (const m of root.listMeshes()) if (m.getName() === "cat_LOD0") m.dispose();
  for (const m of root.listMaterials()) {
    m.setExtension("KHR_materials_specular", null);
    m.setMetallicRoughnessTexture(null);
    m.setMetallicFactor(0).setRoughnessFactor(0.75);
  }
  for (const e of root.listExtensionsUsed()) e.dispose();
  // shrink the 2048 albedo to 512 (python/PIL step, see README)
  const tex = root.listTextures().find((t) => t.getName().includes("albedo"))!;
  tex.setImage(new Uint8Array(await Bun.file(`${SRC}/cat_albedo_512.png`).arrayBuffer()));
  await doc.transform(prune());
  await io.write(`${OUT}/cat.glb`, doc);
  await $`cp ${SRC}/cat_albedo_512.png ${OUT}/cat_albedo.png`;
}

await buildGarden();
await buildCat();
console.log("garden assets written to", OUT);

/**
 * Debug script to test polaroid text layout
 */

// Test names of different lengths
const testNames = [
  'Whiskers',     // 8 chars
  'Mr. Mittens',  // 11 chars  
  'Princess Luna', // 13 chars
  'SuperLongCatName', // 16 chars
  'A Very Long Cat Name', // 20 chars
];

// Current polaroid dimensions
const polaroidWidth = 100;
const polaroidHeight = 130;
const padding = 8;
const bottomPadding = 24;
const photoHeight = 78;

// Calculate available name area
const nameAreaWidth = polaroidWidth - (padding * 2); // 84px
const nameAreaHeight = polaroidHeight - photoHeight - padding - bottomPadding; // 130 - 78 - 8 - 24 = 20px

console.log('Polaroid Text Layout Analysis:');
console.log('============================');
console.log(`Total polaroid: ${polaroidWidth}x${polaroidHeight}px`);
console.log(`Photo area: 84x${photoHeight}px`);
console.log(`Name area: ${nameAreaWidth}x${nameAreaHeight}px`);
console.log(`Font size: 10px`);
console.log(`Line height: 12px`);
console.log('');

// Estimate character width (roughly 6px per character at 10px font)
const estimatedCharWidth = 6;

testNames.forEach(name => {
  const estimatedWidth = name.length * estimatedCharWidth;
  const fits = estimatedWidth <= nameAreaWidth;
  console.log(`"${name}" (${name.length} chars):`);
  console.log(`  Estimated width: ${estimatedWidth}px`);
  console.log(`  Fits in ${nameAreaWidth}px: ${fits ? '✅' : '❌'}`);
  console.log('');
});

console.log('Recommendations:');
console.log('- Names up to 14 characters should fit comfortably');
console.log('- Longer names will be truncated with ellipsis');
console.log('- Current layout optimized for 10-12 character names');

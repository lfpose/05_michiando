const { chromium } = require('playwright');

async function checkMultipleCats() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  
  try {
    await page.goto('http://localhost:8082', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);
    
    // Find all polaroids
    const polaroids = await page.$$('[data-testid^="polaroid-"]');
    console.log(`Found ${polaroids.length} polaroids`);
    
    for (let i = 0; i < polaroids.length; i++) {
      const polaroid = polaroids[i];
      
      // Get positioning info
      const style = await polaroid.evaluate(el => {
        const computed = window.getComputedStyle(el);
        const transform = computed.transform;
        
        // Extract rotation from transform matrix
        let rotation = 0;
        if (transform !== 'none') {
          console.log('Raw transform:', transform);
          const matrix = transform.match(/matrix\\(([^)]+)\\)/);
          if (matrix) {
            const values = matrix[1].split(',').map(v => parseFloat(v.trim()));
            rotation = Math.round(Math.atan2(values[1], values[0]) * (180/Math.PI) * 100) / 100;
          }
        }
        
        return {
          position: computed.position,
          left: computed.left,
          top: computed.top,
          zIndex: computed.zIndex,
          rotation: rotation
        };
      });
      
      // Get cat name
      const nameElement = await polaroid.$('text');
      const name = nameElement ? await nameElement.textContent() : 'Unknown';
      
      console.log(`Polaroid ${i + 1}: ${name}`);
      console.log(`  Position: (${style.left}, ${style.top})`);
      console.log(`  Rotation: ${style.rotation}°`);
      console.log(`  Z-Index: ${style.zIndex}`);
      console.log('---');
    }
    
    // Check room wall dimensions
    const roomWall = await page.$('[data-testid="photo-collection"] > div:nth-child(2)');
    if (roomWall) {
      const wallStyle = await roomWall.evaluate(el => {
        const computed = window.getComputedStyle(el);
        return {
          width: computed.width,
          height: computed.height
        };
      });
      console.log('Room wall dimensions:', wallStyle);
    }
    
  } catch (error) {
    console.log('Error:', error.message);
  } finally {
    await browser.close();
  }
}

checkMultipleCats();

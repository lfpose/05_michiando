const { chromium } = require('playwright');

async function checkPolaroid() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  
  // Listen for all console messages
  page.on('console', msg => {
    console.log('CONSOLE:', msg.type(), msg.text());
  });
  
  page.on('pageerror', error => {
    console.log('PAGE ERROR:', error.message);
  });
  
  try {
    await page.goto('http://localhost:8082', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);
    
    // Check if polaroid is present
    const polaroid = await page.$('[data-testid^="polaroid-"]');
    if (polaroid) {
      console.log('✅ Polaroid component found');
      
      // Check if image loaded
      const image = await polaroid.$('img');
      if (image) {
        console.log('✅ Image element found in polaroid');
        const src = await image.getAttribute('src');
        console.log('Image src:', src);
      }
      
      // Check cat name
      const nameElement = await polaroid.$('text');
      if (nameElement) {
        const name = await nameElement.textContent();
        console.log('Cat name:', name);
      }
    } else {
      console.log('❌ Polaroid component not found');
    }
    
    // Check overall content
    const photoCount = await page.$('[data-testid="photo-count"]');
    if (photoCount) {
      const count = await photoCount.textContent();
      console.log('Photo count:', count);
    }
    
  } catch (error) {
    console.log('Error:', error.message);
  } finally {
    await browser.close();
  }
}

checkPolaroid();

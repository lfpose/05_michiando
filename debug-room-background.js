const { chromium } = require('playwright');

async function checkRoomBackground() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  
  try {
    await page.goto('http://localhost:8082', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);
    
    // Check for ImageBackground element
    const roomScreen = await page.$('[data-testid="room-screen"]');
    if (roomScreen) {
      const backgroundStyle = await roomScreen.evaluate(el => {
        const computed = window.getComputedStyle(el);
        return {
          backgroundImage: computed.backgroundImage,
          backgroundColor: computed.backgroundColor,
        };
      });
      
      console.log('Room background style:', backgroundStyle);
      
      if (backgroundStyle.backgroundImage && backgroundStyle.backgroundImage !== 'none') {
        console.log('✅ Room background image is applied');
      } else {
        console.log('❌ No background image found');
      }
    }
    
    // Check if photo count is visible with new styling
    const photoCount = await page.$('[data-testid="photo-count"]');
    if (photoCount) {
      const countStyle = await photoCount.evaluate(el => {
        const computed = window.getComputedStyle(el);
        return {
          backgroundColor: computed.backgroundColor,
          borderRadius: computed.borderRadius,
          padding: computed.padding,
        };
      });
      console.log('Photo count styling:', countStyle);
    }
    
    // Check if polaroids are still visible over the background
    const polaroids = await page.$$('[data-testid^="polaroid-"]');
    console.log(`Found ${polaroids.length} polaroids over background`);
    
  } catch (error) {
    console.log('Error:', error.message);
  } finally {
    await browser.close();
  }
}

checkRoomBackground();

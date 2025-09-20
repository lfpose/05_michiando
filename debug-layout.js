const { chromium } = require('playwright');

async function checkRoomLayout() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  
  page.on('console', msg => {
    if (msg.type() === 'error') {
      console.log('ERROR:', msg.text());
    }
  });
  
  try {
    await page.goto('http://localhost:8082', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);
    
    // Check if polaroid exists and has positioning
    const polaroid = await page.$('[data-testid^="polaroid-"]');
    if (polaroid) {
      console.log('✅ Polaroid found');
      
      // Check if it has absolute positioning
      const style = await polaroid.evaluate(el => {
        const computed = window.getComputedStyle(el);
        return {
          position: computed.position,
          left: computed.left,
          top: computed.top,
          transform: computed.transform,
          zIndex: computed.zIndex,
        };
      });
      
      console.log('Polaroid positioning:', style);
      
      if (style.position === 'absolute') {
        console.log('✅ Absolute positioning applied');
      }
      
      if (style.transform && style.transform !== 'none') {
        console.log('✅ Rotation transform applied');
      }
      
      if (style.left !== 'auto' && style.top !== 'auto') {
        console.log('✅ Custom position applied');
      }
    } else {
      console.log('❌ No polaroid found');
    }
    
    // Check room wall container
    const roomWall = await page.$('.r-position-u8s1d'); // Looking for relative position class
    if (roomWall) {
      const wallStyle = await roomWall.evaluate(el => {
        const computed = window.getComputedStyle(el);
        return {
          position: computed.position,
          width: computed.width,
          height: computed.height,
        };
      });
      console.log('Room wall style:', wallStyle);
    }
    
  } catch (error) {
    console.log('Error:', error.message);
  } finally {
    await browser.close();
  }
}

checkRoomLayout();

const { chromium } = require('playwright');

async function testDetailNavigation() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  
  try {
    // Go to the main room
    await page.goto('http://localhost:8082', { waitUntil: 'networkidle' });
    await page.waitForTimeout(3000);
    
    console.log('✅ Room page loaded');
    
    // Try to find and click a polaroid
    const polaroid = await page.$('[data-testid^="polaroid-"]');
    if (polaroid) {
      console.log('✅ Found polaroid to click');
      
      // Click the polaroid
      await polaroid.click();
      await page.waitForTimeout(2000);
      
      // Check if we navigated to detail page
      const currentUrl = page.url();
      console.log('Current URL after click:', currentUrl);
      
      if (currentUrl.includes('/detail/')) {
        console.log('✅ Successfully navigated to detail screen');
        
        // Check for detail screen elements
        const backButton = await page.$('[data-testid="back-button"]');
        const detailScreen = await page.$('[data-testid="detail-screen"]');
        
        if (backButton) console.log('✅ Back button found');
        if (detailScreen) console.log('✅ Detail screen container found');
        
        // Check for loading or content
        const loadingIndicator = await page.$('[data-testid="loading-indicator"]');
        if (loadingIndicator) {
          console.log('✅ Loading indicator shows (photo loading)');
        }
        
        // Wait a bit more to see if content loads
        await page.waitForTimeout(3000);
        
        const catName = await page.$('[data-testid="detail-cat-name"]');
        const photoImage = await page.$('[data-testid="detail-photo"]');
        
        if (catName) console.log('✅ Cat name element found');
        if (photoImage) console.log('✅ Photo image element found');
        
        // Test back navigation
        if (backButton) {
          await backButton.click();
          await page.waitForTimeout(1000);
          
          const backUrl = page.url();
          if (!backUrl.includes('/detail/')) {
            console.log('✅ Successfully navigated back to room');
          }
        }
        
      } else {
        console.log('❌ Navigation to detail screen failed');
        console.log('Expected URL to contain /detail/ but got:', currentUrl);
      }
      
    } else {
      console.log('❌ No polaroid found to click');
    }
    
  } catch (error) {
    console.log('❌ Test failed:', error.message);
  } finally {
    await browser.close();
  }
}

testDetailNavigation();

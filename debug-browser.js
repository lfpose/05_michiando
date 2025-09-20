const { chromium } = require('playwright');

async function readBrowserContent() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  
  // Listen for console logs and errors
  page.on('console', msg => {
    console.log('BROWSER CONSOLE:', msg.type(), msg.text());
  });
  
  page.on('pageerror', error => {
    console.log('PAGE ERROR:', error.message);
    console.log('STACK:', error.stack);
  });
  
  try {
    // Navigate to your app
    await page.goto('http://localhost:8082', { waitUntil: 'networkidle' });
    
    // Wait a bit for JavaScript to execute
    await page.waitForTimeout(3000);
    
    // Get the current content
    const content = await page.content();
    console.log('\n=== PAGE CONTENT ===');
    
    // Look for specific elements
    const errorElement = await page.$('[data-testid="error-state"]');
    if (errorElement) {
      const errorText = await errorElement.textContent();
      console.log('ERROR STATE FOUND:', errorText);
    }
    
    const emptyElement = await page.$('[data-testid="empty-state"]');
    if (emptyElement) {
      const emptyText = await emptyElement.textContent();
      console.log('EMPTY STATE FOUND:', emptyText);
    }
    
    const loadingElement = await page.$('[data-testid="loading-indicator"]');
    if (loadingElement) {
      console.log('LOADING STATE FOUND');
    }
    
    // Get all visible text
    const allText = await page.evaluate(() => {
      return document.body.innerText;
    });
    
    console.log('\n=== VISIBLE TEXT ===');
    console.log(allText);
    
  } catch (error) {
    console.log('Script Error:', error);
  } finally {
    await browser.close();
  }
}

readBrowserContent();

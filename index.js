require('./scheduler');
console.log('🤖 Media bot is running...');

// index.js
const cron = require('node-cron');
const runAds = require('./runAds');

console.log('📢 Brand bot is live and scheduling ads...');

// Runs every hour on the hour
cron.schedule('0 * * * *', () => {
  console.log(`[${new Date().toISOString()}] 🔁 Running scheduled ad routine...`);
  runAds();
});
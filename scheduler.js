const cron = require('node-cron');
const postToFacebook = require('./brand-bot/facebook');
const postToInstagram = require('./brand-bot/instagram');

const dailyMessage = "🚀 Boost your brand with us! #Marketing #Growth";
const imageUrl = "https://yourdomain.com/image.jpg"; // Must be publicly accessible

cron.schedule('0 9 * * *', () => {
  console.log('📅 Running daily post...');
  postToFacebook(dailyMessage);
  postToInstagram(imageUrl, dailyMessage);
});

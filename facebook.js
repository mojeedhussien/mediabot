const axios = require('axios');
const { fb } = require('../config');

async function postToFacebook(message) {
  const url = `https://graph.facebook.com/${fb.pageId}/feed`;
  try {
    const res = await axios.post(url, {
      message,
      access_token: fb.accessToken,
    });
    console.log('✅ Facebook post ID:', res.data.id);
  } catch (err) {
    console.error('❌ Facebook post failed:', err.response?.data || err.message);
  }
}

module.exports = postToFacebook;

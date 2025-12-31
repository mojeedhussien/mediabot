require('dotenv').config();
const axios = require('axios');

const PAGE_ID = process.env.FB_PAGE_ID;
const ACCESS_TOKEN = process.env.FB_ACCESS_TOKEN;

const message = "🚀 Hello world! This is a test post from my media bot.";

const url = `https://graph.facebook.com/${PAGE_ID}/feed`;

axios.post(url, {
  message,
  access_token: ACCESS_TOKEN,
})
.then((res) => {
  console.log("✅ Post successful!");
  console.log("Post ID:", res.data.id);
})
.catch((err) => {
  console.error("❌ Post failed.");
  console.error("Error:", err.response?.data || err.message);
});
console.log("✅ fbtest.js is running!");


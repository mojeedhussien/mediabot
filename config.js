require('dotenv').config();

module.exports = {
  fb: {
    pageId: process.env.FB_PAGE_ID,
    accessToken: process.env.FB_ACCESS_TOKEN,
  },
  ig: {
    userId: process.env.IG_USER_ID,
    accessToken: process.env.IG_ACCESS_TOKEN,
  },
};

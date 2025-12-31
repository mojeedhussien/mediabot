package com.brandbot.client;

import com.facebook.ads.sdk.*;
import com.mongodb.client.*;
import org.bson.Document;

import java.io.File;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MarketingApiClient {

    private static final String ACCESS_TOKEN = "YOUR_ACCESS_TOKEN";
    private static final String AD_ACCOUNT_ID = "act_YOUR_AD_ACCOUNT_ID"; // must be in act_123456 format
    private static final String PAGE_ID = "788595997661499";
    private static final String BRAND_NAME = "Brandbot"; // Change this to target a different brand

    public static void main(String[] args) {
        Timer timer = new Timer();

        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                try {
                    runCampaign();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

        long delay = 0; // Start immediately
        long period = 24 * 60 * 60 * 1000; // Repeat every 24 hours

        timer.scheduleAtFixedRate(task, delay, period);
    }

    public static void runCampaign() throws APIException {
        Document adData = getAdContentFromMongo(BRAND_NAME);
        if (adData == null) {
            System.err.println("No ad content found for brand: " + BRAND_NAME);
            return;
        }

        String message = adData.getString("message");
        String link = adData.getString("link");
        String imageHash = adData.getString("image_hash"); // single image
        List<String> imageHashes = (List<String>) adData.get("image_hashes"); // optional multiple images

        APIContext context = new APIContext(ACCESS_TOKEN).enableDebug(true);

        // Step 1: Create a Campaign
        Campaign campaign = new AdAccount(AD_ACCOUNT_ID, context)
            .createCampaign()
            .setName("Brand Awareness Campaign")
            .setObjective(Campaign.EnumObjective.VALUE_LINK_CLICKS)
            .setStatus(Campaign.EnumStatus.VALUE_PAUSED)
            .execute();

        System.out.println("Created Campaign ID: " + campaign.getId());

        // Step 2: Create an Ad Set
        AdSet adSet = new AdAccount(AD_ACCOUNT_ID, context)
            .createAdSet()
            .setName("Ad Set for Brand Promotion")
            .setCampaignId(campaign.getId())
            .setBillingEvent(AdSet.EnumBillingEvent.VALUE_IMPRESSIONS)
            .setOptimizationGoal(AdSet.EnumOptimizationGoal.VALUE_REACH)
            .setDailyBudget(1000L) // in cents
            .setStartTime("2025-09-20T00:00:00-0700")
            .setEndTime("2025-09-30T00:00:00-0700")
            .setStatus(AdSet.EnumStatus.VALUE_PAUSED)
            .execute();

        System.out.println("Created AdSet ID: " + adSet.getId());

        // Step 3: Create an Ad Creative
        AdCreative creative;
        if (imageHashes != null && !imageHashes.isEmpty()) {
            // Carousel creative
            AdCreativeLinkData linkData = new AdCreativeLinkData()
                .setMessage(message)
                .setLink(link);

            for (String hash : imageHashes) {
                AdCreativeLinkDataChildAttachment attachment = new AdCreativeLinkDataChildAttachment()
                    .setLink(link)
                    .setImageHash(hash)
                    .setName("Carousel Item");
                linkData.addChildAttachment(attachment);
            }

            AdCreativeObjectStorySpec storySpec = new AdCreativeObjectStorySpec()
                .setPageId(PAGE_ID)
                .setLinkData(linkData);

            creative = new AdAccount(AD_ACCOUNT_ID, context)
                .createAdCreative()
                .setName("Carousel Creative")
                .setObjectStorySpec(storySpec)
                .execute();

        } else {
            // Single image creative
            AdCreativeLinkData linkData = new AdCreativeLinkData()
                .setMessage(message)
                .setLink(link)
                .setImageHash(imageHash);

            AdCreativeObjectStorySpec storySpec = new AdCreativeObjectStorySpec()
                .setPageId(PAGE_ID)
                .setLinkData(linkData);

            creative = new AdAccount(AD_ACCOUNT_ID, context)
                .createAdCreative()
                .setName("Single Image Creative")
                .setObjectStorySpec(storySpec)
                .execute();
        }

        System.out.println("Created Creative ID: " + creative.getId());

        // Step 4: Create the Ad
        Ad ad = new AdAccount(AD_ACCOUNT_ID, context)
            .createAd()
            .setName("Brand Promotion Ad")
            .setAdsetId(adSet.getId())
            .setCreative(creative)
            .setStatus(Ad.EnumStatus.VALUE_PAUSED)
            .execute();

        System.out.println("Created Ad ID: " + ad.getId());
    }

    public static Document getAdContentFromMongo(String brandName) {
        try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {
            MongoDatabase database = mongoClient.getDatabase("adbot");
            MongoCollection<Document> collection = database.getCollection("ads");
            return collection.find(new Document("brand", brandName)).first();
        }
    }

    // Utility: Upload image(s) to Facebook and get hash(es)
    public static void uploadImages() throws APIException {
        APIContext context = new APIContext(ACCESS_TOKEN).enableDebug(true);

        List<AdImage> uploadedImages = new AdAccount(AD_ACCOUNT_ID, context)
            .createAdImage()
            .addUploadFile("file", new File("C:/Users/User/Downloads/img1.jpeg"))
            .addUploadFile("file", new File("C:/Users/User/Downloads/img2.jpeg"))
            .execute()
            .getImages();

        for (AdImage img : uploadedImages) {
            System.out.println("Uploaded Image Hash: " + img.getFieldHash());
        }
    }
}

package com.dobroedelo.charity.model;

public class Campaign {
    private String id;
    private String fundId;
    private String fundName;
    private String title;
    private String shortDescription;
    private String fullDescription;
    private String category;
    private long targetAmount;
    private long collectedAmount;
    private int donorsCount;
    private int daysLeft;
    private boolean urgent;
    private String bannerKey;

    public Campaign() {
    }

    public Campaign(String id, String fundId, String fundName, String title,
                    String shortDescription, String fullDescription, String category,
                    long targetAmount, long collectedAmount, int donorsCount,
                    int daysLeft, boolean urgent, String bannerKey) {
        this.id = id;
        this.fundId = fundId;
        this.fundName = fundName;
        this.title = title;
        this.shortDescription = shortDescription;
        this.fullDescription = fullDescription;
        this.category = category;
        this.targetAmount = targetAmount;
        this.collectedAmount = collectedAmount;
        this.donorsCount = donorsCount;
        this.daysLeft = daysLeft;
        this.urgent = urgent;
        this.bannerKey = bannerKey;
    }

    public int getProgressPercent() {
        if (targetAmount <= 0) return 0;
        long pct = (collectedAmount * 100L) / targetAmount;
        if (pct < 0) return 0;
        if (pct > 100) return 100;
        return (int) pct;
    }

    public long getRemainingAmount() {
        long diff = targetAmount - collectedAmount;
        return Math.max(0L, diff);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFundId() { return fundId; }
    public void setFundId(String fundId) { this.fundId = fundId; }

    public String getFundName() { return fundName; }
    public void setFundName(String fundName) { this.fundName = fundName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getShortDescription() { return shortDescription; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }

    public String getFullDescription() { return fullDescription; }
    public void setFullDescription(String fullDescription) { this.fullDescription = fullDescription; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getTargetAmount() { return targetAmount; }
    public void setTargetAmount(long targetAmount) { this.targetAmount = targetAmount; }

    public long getCollectedAmount() { return collectedAmount; }
    public void setCollectedAmount(long collectedAmount) { this.collectedAmount = collectedAmount; }

    public int getDonorsCount() { return donorsCount; }
    public void setDonorsCount(int donorsCount) { this.donorsCount = donorsCount; }

    public int getDaysLeft() { return daysLeft; }
    public void setDaysLeft(int daysLeft) { this.daysLeft = daysLeft; }

    public boolean isUrgent() { return urgent; }
    public void setUrgent(boolean urgent) { this.urgent = urgent; }

    public String getBannerKey() { return bannerKey; }
    public void setBannerKey(String bannerKey) { this.bannerKey = bannerKey; }
}

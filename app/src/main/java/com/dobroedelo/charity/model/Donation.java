package com.dobroedelo.charity.model;

public class Donation {
    private String id;
    private String campaignId;
    private String campaignTitle;
    private String fundName;
    private String userId;
    private String donorName;
    private long amount;
    private boolean recurring;
    private boolean anonymous;
    private String paymentMethod;
    private String comment;
    private long createdAt;

    public Donation() {
    }

    public Donation(String id, String campaignId, String campaignTitle, String fundName,
                    String userId, String donorName, long amount, boolean recurring,
                    boolean anonymous, String paymentMethod, String comment, long createdAt) {
        this.id = id;
        this.campaignId = campaignId;
        this.campaignTitle = campaignTitle;
        this.fundName = fundName;
        this.userId = userId;
        this.donorName = donorName;
        this.amount = amount;
        this.recurring = recurring;
        this.anonymous = anonymous;
        this.paymentMethod = paymentMethod;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public String getDisplayDonorName() {
        if (anonymous || donorName == null || donorName.trim().isEmpty()) {
            return "Аноним";
        }
        return donorName.trim();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCampaignId() { return campaignId; }
    public void setCampaignId(String campaignId) { this.campaignId = campaignId; }

    public String getCampaignTitle() { return campaignTitle; }
    public void setCampaignTitle(String campaignTitle) { this.campaignTitle = campaignTitle; }

    public String getFundName() { return fundName; }
    public void setFundName(String fundName) { this.fundName = fundName; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }

    public boolean isAnonymous() { return anonymous; }
    public void setAnonymous(boolean anonymous) { this.anonymous = anonymous; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}

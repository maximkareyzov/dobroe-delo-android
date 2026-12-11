package com.dobroedelo.charity.model;

public class Fund {
    private String id;
    private String name;
    private String description;
    private String inn;
    private String city;
    private boolean verified;
    private String reportSummary;
    private long totalRaised;

    // пустой конструктор нужен для десериализации Cloud Firestore
    public Fund() {
    }

    public Fund(String id, String name, String description, String inn, String city,
                boolean verified, String reportSummary, long totalRaised) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.inn = inn;
        this.city = city;
        this.verified = verified;
        this.reportSummary = reportSummary;
        this.totalRaised = totalRaised;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInn() { return inn; }
    public void setInn(String inn) { this.inn = inn; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public String getReportSummary() { return reportSummary; }
    public void setReportSummary(String reportSummary) { this.reportSummary = reportSummary; }

    public long getTotalRaised() { return totalRaised; }
    public void setTotalRaised(long totalRaised) { this.totalRaised = totalRaised; }
}

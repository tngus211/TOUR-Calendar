package com.tour.dto;

import java.io.Serializable;
import java.sql.Timestamp;

/** 지역별 날씨 DTO */
public class WeatherDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int weatherId;
    private String areaCode;
    private String areaName;
    private int nx;
    private int ny;
    private double temperature;
    private String skyCondition;
    private int pop;
    private boolean outdoorGood;
    private Timestamp updatedAt;

    public WeatherDTO() {}

    public int getWeatherId() { return weatherId; }
    public void setWeatherId(int weatherId) { this.weatherId = weatherId; }
    public String getAreaCode() { return areaCode; }
    public void setAreaCode(String areaCode) { this.areaCode = areaCode; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public int getNx() { return nx; }
    public void setNx(int nx) { this.nx = nx; }
    public int getNy() { return ny; }
    public void setNy(int ny) { this.ny = ny; }
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public String getSkyCondition() { return skyCondition; }
    public void setSkyCondition(String skyCondition) { this.skyCondition = skyCondition; }
    public int getPop() { return pop; }
    public void setPop(int pop) { this.pop = pop; }
    public boolean isOutdoorGood() { return outdoorGood; }
    public void setOutdoorGood(boolean outdoorGood) { this.outdoorGood = outdoorGood; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /** 데이터 가공: 비/눈이거나 강수확률 50% 이상이면 true */
    public boolean isRainyOrSnowy() {
        return "비".equals(skyCondition) || "눈".equals(skyCondition) || pop >= 50;
    }

    /** 날씨 기반 추천 유형: 비/눈/강수확률 높음 → INDOOR, 아니면 OUTDOOR */
    public String getRecommendedType() {
        return isRainyOrSnowy() ? "INDOOR" : "OUTDOOR";
    }

    public String getSkyIcon() {
        if (skyCondition == null) return "❔";
        switch (skyCondition) {
            case "맑음":     return "☀️";
            case "구름많음": return "⛅";
            case "흐림":     return "☁️";
            case "비":       return "🌧️";
            case "눈":       return "❄️";
            default:         return "🌡️";
        }
    }

    public String getAdvice() {
        return isRainyOrSnowy() ? "실내 활동 추천" : "야외 활동 좋음";
    }
}

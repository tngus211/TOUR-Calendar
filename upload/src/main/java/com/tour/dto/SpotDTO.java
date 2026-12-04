package com.tour.dto;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.tour.util.AreaUtil;

/** 관광지/축제 DTO */
public class SpotDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 이미지가 없을 때 보여줄 기본 이미지 (webapp 기준 상대 경로) */
    public static final String DEFAULT_IMAGE = "images/no-image.svg";

    /** 로컬 이미지 폴더 (webapp 기준). DB 의 image_url 에 파일명만 있으면 이 폴더에서 찾는다 */
    private static final String LOCAL_IMAGE_DIR = "images/spots/";

    private static final DateTimeFormatter PERIOD_FMT = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private int spotId;
    private String contentId;
    private String title;
    private String areaCode;
    private String addr;
    private String imageUrl;
    private String contentType; // SPOT / FESTIVAL
    private String spotType; // INDOOR / OUTDOOR
    private Date eventStartDate;
    private Date eventEndDate;

    /** 현재 날씨 기준 추천 여부 (DB 컬럼 아님, 서블릿에서 계산) */
    private boolean recommended;

    public SpotDTO() {}

    public int getSpotId() { return spotId; }
    public void setSpotId(int spotId) { this.spotId = spotId; }
    public String getContentId() { return contentId; }
    public void setContentId(String contentId) { this.contentId = contentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAreaCode() { return areaCode; }
    public void setAreaCode(String areaCode) { this.areaCode = areaCode; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public String getSpotType() { return spotType; }
    public void setSpotType(String spotType) { this.spotType = spotType; }
    public Date getEventStartDate() { return eventStartDate; }
    public void setEventStartDate(Date eventStartDate) { this.eventStartDate = eventStartDate; }
    public Date getEventEndDate() { return eventEndDate; }
    public void setEventEndDate(Date eventEndDate) { this.eventEndDate = eventEndDate; }
    public boolean isRecommended() { return recommended; }
    public void setRecommended(boolean recommended) { this.recommended = recommended; }

    // ---------- 화면 표시용 가공 값 ----------

    public String getAreaName() { return AreaUtil.getName(areaCode); }

    /**
     * 화면에 표시할 이미지 경로.
     * - http(s):// 로 시작하면 API 가 준 외부 이미지 → 그대로 사용
     * - 그 외(예: "국립중앙박물관.jpg")는 로컬 파일명 → images/spots/ 아래 파일로 변환 (한글/공백은 URL 인코딩)
     * - 비어 있으면 기본 이미지
     */
    public String getDisplayImage() {
        if (imageUrl == null || imageUrl.trim().isEmpty()) return DEFAULT_IMAGE;
        String v = imageUrl.trim();
        String lower = v.toLowerCase();
        if (lower.startsWith("http://") || lower.startsWith("https://")) return v;
        try {
            return LOCAL_IMAGE_DIR + URLEncoder.encode(v, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return DEFAULT_IMAGE;
        }
    }

    public boolean isFestival() { return "FESTIVAL".equals(contentType); }

    public String getContentTypeLabel() { return isFestival() ? "축제" : "관광지"; }

    public String getSpotTypeLabel() { return "INDOOR".equals(spotType) ? "실내" : "야외"; }

    /** 진행 상태 코드: UPCOMING / ONGOING / ENDED (축제가 아니면 빈 문자열) */
    public String getStatusCode() {
        if (!isFestival() || eventStartDate == null || eventEndDate == null) return "";
        LocalDate today = LocalDate.now();
        LocalDate start = eventStartDate.toLocalDate();
        LocalDate end = eventEndDate.toLocalDate();
        if (today.isBefore(start)) return "UPCOMING";
        if (today.isAfter(end)) return "ENDED";
        return "ONGOING";
    }

    /** 데이터 가공: [진행중] / [예정] / [종료] */
    public String getStatus() {
        switch (getStatusCode()) {
            case "UPCOMING": return "[예정]";
            case "ONGOING": return "[진행중]";
            case "ENDED": return "[종료]";
            default: return "";
        }
    }

    /** "2026.12.01 ~ 2026.12.25" 형태의 기간 문자열 (축제만) */
    public String getPeriod() {
        if (eventStartDate == null || eventEndDate == null) return "";
        return eventStartDate.toLocalDate().format(PERIOD_FMT) + " ~ " + eventEndDate.toLocalDate().format(PERIOD_FMT);
    }
}
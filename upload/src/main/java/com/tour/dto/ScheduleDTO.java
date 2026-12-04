package com.tour.dto;

import java.io.Serializable;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 여행 일정/즐겨찾기 DTO (조회 시 관광지·날씨 정보를 함께 담는다) */
public class ScheduleDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int scheduleId;
    private int memberNo;
    private int spotId;
    private Date visitDate;
    private String memo;
    private boolean favorite;

    /** 조인으로 채워지는 값 */
    private SpotDTO spot;
    private WeatherDTO weather;   // 날씨 데이터가 없으면 null

    public ScheduleDTO() {}

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }
    public int getMemberNo() { return memberNo; }
    public void setMemberNo(int memberNo) { this.memberNo = memberNo; }
    public int getSpotId() { return spotId; }
    public void setSpotId(int spotId) { this.spotId = spotId; }
    public Date getVisitDate() { return visitDate; }
    public void setVisitDate(Date visitDate) { this.visitDate = visitDate; }
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public SpotDTO getSpot() { return spot; }
    public void setSpot(SpotDTO spot) { this.spot = spot; }
    public WeatherDTO getWeather() { return weather; }
    public void setWeather(WeatherDTO weather) { this.weather = weather; }

    /** 오늘부터 방문 예정일까지 남은 일수 (지났으면 음수) */
    public long getDDay() {
        if (visitDate == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), visitDate.toLocalDate());
    }

    /** "D-3", "D-Day", "D+2" */
    public String getDDayText() {
        long d = getDDay();
        if (d == 0) return "D-Day";
        return d > 0 ? "D-" + d : "D+" + (-d);
    }

    /** 야외 일정인데 해당 지역이 비/눈이면 경고 문구 */
    public String getWeatherWarning() {
        if (weather != null && spot != null
                && "OUTDOOR".equals(spot.getSpotType()) && weather.isRainyOrSnowy()) {
            return "야외 일정인데 비/눈 소식이 있어요. 실내 대안도 고려해 보세요.";
        }
        return "";
    }
}

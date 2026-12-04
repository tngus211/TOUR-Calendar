package com.tour.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 지역 코드(TourAPI 기준) / 지역명 / 기상청 단기예보 격자 좌표(nx, ny) 매핑. 도 단위 지역은 도청 소재지 기준. */
public final class AreaUtil {

    /** JSP EL 에서 ${area.code}, ${area.name} 으로 사용 */
    public static final class Area {
        private final String code;
        private final String name;
        private final int nx;   // 기상청 격자 X
        private final int ny;   // 기상청 격자 Y

        private Area(String code, String name, int nx, int ny) {
            this.code = code;
            this.name = name;
            this.nx = nx;
            this.ny = ny;
        }
        public String getCode() { return code; }
        public String getName() { return name; }
        public int getNx() { return nx; }
        public int getNy() { return ny; }
    }

    private static final Map<String, Area> AREAS = new LinkedHashMap<>();

    static {
        add("1", "서울", 60, 127);
        add("2", "인천", 55, 124);
        add("3", "대전", 67, 100);
        add("4", "대구", 89, 90);
        add("5", "광주", 58, 74);
        add("6", "부산", 98, 76);
        add("7", "울산", 102, 84);
        add("8", "세종", 66, 103);
        add("31", "경기", 60, 121);
        add("32", "강원", 73, 134);
        add("33", "충북", 69, 107);
        add("34", "충남", 55, 106);
        add("35", "경북", 91, 106);
        add("36", "경남", 90, 77);
        add("37", "전북", 63, 89);
        add("38", "전남", 51, 67);
        add("39", "제주", 52, 38);
    }

    /** 주소 앞부분 → 지역코드 (TourAPI 응답의 addr1 로 지역을 판별) */
    private static final String[][] ADDR_PREFIX = {
        {"서울", "1"}, {"인천", "2"}, {"대전", "3"}, {"대구", "4"}, {"광주", "5"},
        {"부산", "6"}, {"울산", "7"}, {"세종", "8"}, {"경기", "31"}, {"강원", "32"},
        {"충청북", "33"}, {"충북", "33"}, {"충청남", "34"}, {"충남", "34"},
        {"경상북", "35"}, {"경북", "35"}, {"경상남", "36"}, {"경남", "36"},
        {"전라북", "37"}, {"전북", "37"}, {"전라남", "38"}, {"전남", "38"}, {"제주", "39"}
    };

    private AreaUtil() {}

    private static void add(String code, String name, int nx, int ny) {
        AREAS.put(code, new Area(code, name, nx, ny));
    }

    public static List<Area> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(AREAS.values()));
    }

    public static boolean isValidCode(String code) {
        return code != null && AREAS.containsKey(code);
    }

    /** 코드 → 지역명 (모르는 코드면 코드 그대로 반환) */
    public static String getName(String code) {
        Area a = AREAS.get(code);
        return a == null ? String.valueOf(code) : a.getName();
    }

    /** 주소 문자열에서 지역코드 추출 (못 찾으면 null) */
    public static String codeFromAddress(String addr) {
        if (addr == null) return null;
        String a = addr.trim();
        for (String[] p : ADDR_PREFIX) {
            if (a.startsWith(p[0])) return p[1];
        }
        return null;
    }
}

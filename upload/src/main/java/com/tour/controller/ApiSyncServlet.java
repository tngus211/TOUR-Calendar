package com.tour.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tour.dao.SpotDAO;
import com.tour.dao.WeatherDAO;
import com.tour.dto.SpotDTO;
import com.tour.dto.WeatherDTO;
import com.tour.util.ApiConfig;
import com.tour.util.AreaUtil;
import com.tour.util.WebUtil;

/**
 * 외부 Open API 호출 → Gson JSON 파싱 → DTO 변환/가공 → MySQL 적재(INSERT/UPDATE)
 * - 기상청 단기예보 VilageFcstInfoService_2.0 /getVilageFcst : 지역(격자 nx, ny)별 기온/하늘/강수/강수확률
 * - 한국관광공사 KorService2 /searchFestival2, /areaBasedList2 : 축제, 관광지/문화시설
 *
 * API 키와 End Point 는 소스에 쓰지 않고 config.properties 에서 읽는다 (ApiConfig).
 * 공공데이터포털 인증키는 URLEncoder 로 다시 인코딩하면 인증 오류가 나므로 읽은 문자열 그대로 serviceKey= 뒤에 붙인다.
 */
@WebServlet("/apiSync.do")
public class ApiSyncServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String OP_WEATHER = "getVilageFcst";
    private static final String OP_FESTIVAL = "searchFestival2";
    private static final String OP_AREA_LIST = "areaBasedList2";

    private static final int[] SPOT_CONTENT_TYPES = { 12, 14 }; // 12: 관광지, 14: 문화시설
    private static final int PAGE_SIZE = 100;
    private static final int MAX_PAGES = 3; // 종류당 최대 300건
    private static final int TIMEOUT_MS = 10_000;

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    /** 기상청 단기예보 발표 시각 (02, 05, 08, 11, 14, 17, 20, 23시) */
    private static final int[] FCST_BASE_HOURS = { 2, 5, 8, 11, 14, 17, 20, 23 };

    /** 제목/주소에 이 단어가 있으면 실내(INDOOR)로 분류 */
    private static final String[] INDOOR_KEYWORDS = {
        "박물관", "미술관", "전시", "아쿠아리움", "수족관", "실내", "갤러리", "과학관", "도서관", "기념관",
        "체험관", "공연장", "극장", "영화", "쇼핑", "백화점", "아트센터", "문화원", "문화관", "박람회"
    };

    private final WeatherDAO weatherDAO = new WeatherDAO();
    private final SpotDAO spotDAO = new SpotDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/first.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        if (WebUtil.getLoginMember(req) == null) {
            WebUtil.alertAndGo(resp, "로그인이 필요한 기능입니다.", "login.jsp");
            return;
        }

        StringBuilder msg = new StringBuilder();

        // ---- 날씨 동기화 (기상청) ----
        try {
            if (!ApiConfig.isConfigured("weather.api.key")) {
                msg.append("[날씨] config.properties 의 weather.api.key 가 설정되지 않아 건너뛰었습니다. ");
            } else {
                msg.append(syncWeather()).append(' ');
            }
        } catch (Exception e) {
            e.printStackTrace();
            msg.append("[날씨] 실패: ").append(e.getMessage()).append(' ');
        }

        // ---- 관광지/축제 동기화 (한국관광공사) ----
        try {
            if (!ApiConfig.isConfigured("tour.api.key")) {
                msg.append("[관광정보] config.properties 의 tour.api.key 가 설정되지 않아 건너뛰었습니다.");
            } else {
                msg.append(syncTour());
            }
        } catch (Exception e) {
            e.printStackTrace();
            msg.append("[관광정보] 실패: ").append(e.getMessage());
        }

        WebUtil.flash(req.getSession(), msg.toString().trim());
        resp.sendRedirect(req.getContextPath() + "/spots.do");
    }

    // ------------------------------------------------------------------
    // 날씨 : 기상청 단기예보조회 (getVilageFcst)
    // ------------------------------------------------------------------

    private String syncWeather() {
        int ok = 0;
        int fail = 0;
        String lastError = "";
        for (AreaUtil.Area area : AreaUtil.getAll()) {
            try {
                weatherDAO.upsert(fetchWeather(area, LocalDateTime.now(KST)));
                ok++;
            } catch (Exception e) {
                fail++;
                lastError = e.getMessage();
                // 처음부터 계속 실패하면(키 오류 등) 17번 반복하지 않고 중단
                if (ok == 0 && fail >= 3) break;
            }
        }
        String result = "[날씨] " + ok + "개 지역 갱신";
        if (fail > 0) {
            result += ", " + fail + "개 실패(" + lastError + ")";
        }
        return result + ".";
    }

    private WeatherDTO fetchWeather(AreaUtil.Area area, LocalDateTime now) throws IOException {
        LocalDateTime base = calcBaseDateTime(now);
        String url = ApiConfig.getRequired("weather.api.endpoint") + "/" + OP_WEATHER
                + "?serviceKey=" + ApiConfig.getRequired("weather.api.key") // 인코딩 없이 그대로
                + "&pageNo=1&numOfRows=300&dataType=JSON"
                + "&base_date=" + base.format(DateTimeFormatter.BASIC_ISO_DATE)
                + "&base_time=" + base.format(DateTimeFormatter.ofPattern("HHmm"))
                + "&nx=" + area.getNx() + "&ny=" + area.getNy();

        String body = httpGet(url);
        JsonObject root;
        try {
            root = JsonParser.parseString(body).getAsJsonObject();
        } catch (RuntimeException e) {
            // 인증키 오류 등은 JSON 이 아닌 XML 로 응답되는 경우가 있다
            throw new IOException("기상청 응답을 JSON으로 읽을 수 없습니다(인증키/활용신청 확인): " + abbreviate(body));
        }
        return parseForecast(root, area, now);
    }

    /**
     * 단기예보 발표 기준 일시 계산.
     * 발표 시각(02,05,...,23시) 후 약 10분 뒤부터 조회되므로, 현재 시각에서 15분을 뺀 시각 이하의 가장 최근 발표 시각을 쓴다.
     * 02시 이전이면 전날 23시 발표분을 쓴다.
     */
    static LocalDateTime calcBaseDateTime(LocalDateTime now) {
        LocalDateTime ref = now.minusMinutes(15);
        int hour = ref.getHour();
        int baseHour = -1;
        for (int h : FCST_BASE_HOURS) {
            if (h <= hour) baseHour = h;
        }
        if (baseHour < 0) {
            return ref.toLocalDate().minusDays(1).atTime(23, 0);
        }
        return ref.toLocalDate().atTime(baseHour, 0);
    }

    /**
     * getVilageFcst 응답(JSON) → WeatherDTO 로 가공.
     * 응답에는 시간대별(fcstDate/fcstTime) · 항목별(category) 행이 섞여 있으므로,
     * 현재 시각 이후 가장 가까운 예보 시각의 TMP(기온), SKY(하늘), PTY(강수형태), POP(강수확률)를 골라 쓴다.
     */
    static WeatherDTO parseForecast(JsonObject root, AreaUtil.Area area, LocalDateTime now) throws IOException {
        JsonObject response = root.has("response") ? root.getAsJsonObject("response") : null;
        if (response == null) {
            // {"result":{"resultCode":"...","resultMsg":"..."}} 형태 등의 오류 응답
            throw new IOException("기상청 오류 응답: " + abbreviate(root.toString()));
        }
        JsonObject header = response.getAsJsonObject("header");
        String code = str(header, "resultCode");
        if (!"00".equals(code)) {
            throw new IOException("기상청 오류(" + code + "): " + str(header, "resultMsg"));
        }

        JsonObject bodyObj = response.getAsJsonObject("body");
        JsonElement itemsEl = bodyObj == null ? null : bodyObj.get("items");
        if (itemsEl == null || !itemsEl.isJsonObject() || itemsEl.getAsJsonObject().get("item") == null) {
            throw new IOException("기상청 예보 데이터가 비어 있습니다.");
        }
        JsonElement itemEl = itemsEl.getAsJsonObject().get("item");
        JsonArray items;
        if (itemEl.isJsonArray()) {
            items = itemEl.getAsJsonArray();
        } else {
            items = new JsonArray();
            items.add(itemEl);
        }

        // 현재 시각(정시)과 같거나 이후인 예보 시각 중 가장 이른 것 찾기 (yyyyMMddHHmm 문자열은 사전순 = 시간순)
        String nowKey = now.format(DateTimeFormatter.ofPattern("yyyyMMddHH")) + "00";
        String targetKey = null;
        for (JsonElement el : items) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            String key = str(o, "fcstDate") + str(o, "fcstTime");
            if (key.length() == 12 && key.compareTo(nowKey) >= 0
                    && (targetKey == null || key.compareTo(targetKey) < 0)) {
                targetKey = key;
            }
        }
        if (targetKey == null) {
            throw new IOException("현재 시각 이후의 예보 데이터가 없습니다.");
        }

        String tmp = null, sky = null, pty = null, pop = null;
        for (JsonElement el : items) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            if (!targetKey.equals(str(o, "fcstDate") + str(o, "fcstTime"))) continue;
            switch (str(o, "category")) {
                case "TMP": tmp = str(o, "fcstValue"); break;
                case "SKY": sky = str(o, "fcstValue"); break;
                case "PTY": pty = str(o, "fcstValue"); break;
                case "POP": pop = str(o, "fcstValue"); break;
                default: break;
            }
        }
        if (tmp == null || sky == null || pty == null) {
            throw new IOException("예보 항목(TMP/SKY/PTY)이 부족합니다.");
        }

        double temperature;
        int popValue;
        try {
            temperature = Double.parseDouble(tmp);
            popValue = (pop == null || pop.isEmpty()) ? 0 : (int) Math.round(Double.parseDouble(pop));
        } catch (NumberFormatException e) {
            throw new IOException("예보 값을 숫자로 읽을 수 없습니다.");
        }

        String skyCondition = toSkyCondition(sky, pty);

        WeatherDTO w = new WeatherDTO();
        w.setAreaCode(area.getCode());
        w.setAreaName(area.getName());
        w.setNx(area.getNx());
        w.setNy(area.getNy());
        w.setTemperature(temperature);
        w.setSkyCondition(skyCondition);
        w.setPop(popValue);
        // 데이터 가공: 강수확률 50% 미만 & 맑음/구름많음이면 야외활동 적합
        w.setOutdoorGood(popValue < 50 && ("맑음".equals(skyCondition) || "구름많음".equals(skyCondition)));
        return w;
    }

    /**
     * 기상청 코드 → 맑음/구름많음/흐림/비/눈
     * PTY(강수형태): 0 없음, 1 비, 2 비/눈, 3 눈, 4 소나기, 5 빗방울, 6 빗방울눈날림, 7 눈날림
     * SKY(하늘상태): 1 맑음, 3 구름많음, 4 흐림
     */
    static String toSkyCondition(String sky, String pty) {
        switch (pty) {
            case "1": case "2": case "4": case "5": case "6":
                return "비";
            case "3": case "7":
                return "눈";
            default:
                break;
        }
        switch (sky) {
            case "1": return "맑음";
            case "3": return "구름많음";
            default: return "흐림";
        }
    }

    // ------------------------------------------------------------------
    // 관광지 / 축제 : 한국관광공사 KorService2
    // ------------------------------------------------------------------

    private String syncTour() throws Exception {
        // content_id 중복 제거를 위해 Map 사용
        Map<String, SpotDTO> festivals = new LinkedHashMap<>();
        Map<String, SpotDTO> spots = new LinkedHashMap<>();

        // 이미 시작한(진행 중인) 축제도 받기 위해 30일 전부터 조회. 종료된 축제는 [종료]로 분류된다.
        String from = LocalDate.now(KST).minusDays(30).format(DateTimeFormatter.BASIC_ISO_DATE);
        for (SpotDTO s : fetchTourItems(OP_FESTIVAL, "&arrange=A&eventStartDate=" + from, "FESTIVAL", 15)) {
            festivals.put(s.getContentId(), s);
        }
        for (int type : SPOT_CONTENT_TYPES) {
            for (SpotDTO s : fetchTourItems(OP_AREA_LIST, "&arrange=Q&contentTypeId=" + type, "SPOT", type)) {
                spots.put(s.getContentId(), s);
            }
        }

        List<SpotDTO> all = new ArrayList<>(festivals.values());
        all.addAll(spots.values());
        int[] r = spotDAO.upsertAll(all);

        return "[관광정보] 축제 " + festivals.size() + "건, 관광지 " + spots.size() + "건 처리 (신규 "
                + r[0] + " / 갱신 " + r[1] + ").";
    }

    private List<SpotDTO> fetchTourItems(String operation, String extraParams, String kind, int contentTypeId)
            throws IOException {
        List<SpotDTO> result = new ArrayList<>();

        for (int page = 1; page <= MAX_PAGES; page++) {
            String url = ApiConfig.getRequired("tour.api.endpoint") + "/" + operation
                    + "?serviceKey=" + ApiConfig.getRequired("tour.api.key") // 인코딩 없이 그대로
                    + "&MobileOS=ETC&MobileApp=TourCalendar&_type=json"
                    + "&numOfRows=" + PAGE_SIZE + "&pageNo=" + page + extraParams;
            String body = httpGet(url);

            JsonObject root;
            try {
                root = JsonParser.parseString(body).getAsJsonObject();
            } catch (RuntimeException e) {
                // 인증키 오류 등은 JSON 이 아닌 XML 로 응답되는 경우가 있다
                throw new IOException("TourAPI 응답을 JSON으로 읽을 수 없습니다(인증키/활용신청 확인): " + abbreviate(body));
            }

            JsonObject response = root.has("response") ? root.getAsJsonObject("response") : null;
            if (response == null) {
                throw new IOException("TourAPI 오류: " + abbreviate(body));
            }
            JsonObject header = response.getAsJsonObject("header");
            String code = str(header, "resultCode");
            if (!"0000".equals(code) && !"00".equals(code)) {
                throw new IOException("TourAPI 오류(" + code + "): " + str(header, "resultMsg"));
            }

            JsonObject bodyObj = response.getAsJsonObject("body");
            int totalCount = (bodyObj != null && bodyObj.has("totalCount")) ? bodyObj.get("totalCount").getAsInt() : 0;

            // 결과가 없으면 items 가 "" (빈 문자열)로 오기 때문에 객체인지 먼저 확인
            JsonElement itemsEl = bodyObj == null ? null : bodyObj.get("items");
            if (itemsEl == null || !itemsEl.isJsonObject()) break;
            JsonElement itemEl = itemsEl.getAsJsonObject().get("item");
            if (itemEl == null) break;

            // item 이 1건이면 객체, 여러 건이면 배열로 오는 경우를 모두 처리
            JsonArray arr;
            if (itemEl.isJsonArray()) {
                arr = itemEl.getAsJsonArray();
            } else {
                arr = new JsonArray();
                arr.add(itemEl);
            }

            for (JsonElement el : arr) {
                if (!el.isJsonObject()) continue;
                SpotDTO dto = toSpot(el.getAsJsonObject(), kind, contentTypeId);
                if (dto != null) result.add(dto);
            }
            if (page * PAGE_SIZE >= totalCount) break;
        }
        return result;
    }

    /** JSON 한 건 → SpotDTO (지역 판별, 실내/야외 분류, 날짜 변환 등 데이터 가공) */
    private SpotDTO toSpot(JsonObject o, String kind, int fallbackContentTypeId) {
        String contentId = str(o, "contentid");
        String title = str(o, "title");
        if (contentId.isEmpty() || title.isEmpty()) return null;

        String addr = (str(o, "addr1") + " " + str(o, "addr2")).trim();

        // 지역코드: 주소 앞부분으로 판별 → 실패하면 응답의 areacode 사용
        String area = AreaUtil.codeFromAddress(addr);
        if (area == null) {
            String raw = str(o, "areacode");
            if (AreaUtil.isValidCode(raw)) area = raw;
        }
        if (area == null) return null; // 지역을 알 수 없는 데이터는 건너뜀

        String image = str(o, "firstimage");
        if (image.isEmpty()) image = str(o, "firstimage2");

        SpotDTO s = new SpotDTO();
        s.setContentId(cut(contentId, 30));
        s.setTitle(cut(title, 150));
        s.setAreaCode(area);
        s.setAddr(cut(addr, 255));
        s.setImageUrl(image.isEmpty() ? null : cut(image, 500));
        s.setContentType(kind);

        String typeIdStr = str(o, "contenttypeid");
        int typeId = typeIdStr.matches("\\d+") ? Integer.parseInt(typeIdStr) : fallbackContentTypeId;
        s.setSpotType(classifySpotType(title + " " + addr, typeId));

        if ("FESTIVAL".equals(kind)) {
            Date start = parseDate(str(o, "eventstartdate"));
            Date end = parseDate(str(o, "eventenddate"));
            if (start == null || end == null) return null; // 기간 정보가 없는 축제는 제외
            s.setEventStartDate(start);
            s.setEventEndDate(end);
        }
        return s;
    }

    /** 데이터 가공: 키워드 분석으로 실내/야외 분류 */
    private String classifySpotType(String text, int contentTypeId) {
        for (String k : INDOOR_KEYWORDS) {
            if (text.contains(k)) return "INDOOR";
        }
        if (text.contains("야외")) return "OUTDOOR";
        return contentTypeId == 14 ? "INDOOR" : "OUTDOOR"; // 문화시설은 기본 실내
    }

    // ------------------------------------------------------------------
    // 공통 도우미
    // ------------------------------------------------------------------

    private String httpGet(String urlStr) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");

            int code = conn.getResponseCode();
            InputStream in = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            String body = readAll(in);
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code + " " + abbreviate(body));
            }
            return body;
        } finally {
            conn.disconnect();
        }
    }

    private String readAll(InputStream in) throws IOException {
        if (in == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    private static String str(JsonObject o, String key) {
        if (o == null || !o.has(key) || o.get(key).isJsonNull()) return "";
        JsonElement e = o.get(key);
        return e.isJsonPrimitive() ? e.getAsString().trim() : "";
    }

    private static Date parseDate(String yyyymmdd) {
        if (yyyymmdd == null || yyyymmdd.length() != 8) return null;
        try {
            return Date.valueOf(LocalDate.parse(yyyymmdd, DateTimeFormatter.BASIC_ISO_DATE));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static String abbreviate(String s) {
        if (s == null) return "";
        String t = s.trim();
        // 오류 메시지에 인증키가 섞여 들어가도 화면/로그에 노출되지 않게 가린다
        for (String k : new String[] { "weather.api.key", "tour.api.key" }) {
            try {
                String key = ApiConfig.get(k);
                if (key != null && !key.isEmpty()) t = t.replace(key, "***");
            } catch (IllegalStateException ignore) {
                // 설정 파일이 없으면 가릴 키도 없다
            }
        }
        return (t.length() <= 200 ? t : t.substring(0, 200) + "...");
    }
}

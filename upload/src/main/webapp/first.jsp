<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- 서블릿을 거치지 않고 직접 열었을 때 데이터를 먼저 준비하도록 FirstServlet 으로 전달 --%>
<c:if test="${empty requestScope.loaded}">
  <jsp:forward page="/first.do" />
</c:if>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>TOUR Calendar</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
<jsp:include page="Header.jsp" />

<div class="container">
  <c:if test="${not empty errorMsg}">
    <div class="alert alert-danger"><c:out value="${errorMsg}" /></div>
  </c:if>

  <div class="row g-4">
    <%-- 좌측: 날씨 카드 --%>
    <div class="col-md-4">
      <div class="card shadow-sm">
        <div class="card-body text-center">
          <c:choose>
            <c:when test="${not empty weather}">
              <form method="get" action="${pageContext.request.contextPath}/first.do" class="mb-3">
                <select name="area" class="form-select form-select-sm" onchange="this.form.submit()" aria-label="지역 선택">
                  <c:forEach var="w" items="${weatherList}">
                    <option value="${w.areaCode}" ${w.areaCode == weather.areaCode ? 'selected' : ''}>
                      <c:out value="${w.areaName}" />
                    </option>
                  </c:forEach>
                </select>
              </form>
              <h5 class="card-title"><c:out value="${weather.areaName}" /> 현재 날씨</h5>
              <div class="weather-emoji my-2"><c:out value="${weather.skyIcon}" /></div>
              <div class="display-5 fw-semibold">
                <fmt:formatNumber value="${weather.temperature}" maxFractionDigits="1" />℃
              </div>
              <div class="text-muted mb-2"><c:out value="${weather.skyCondition}" /> · 강수확률 ${weather.pop}%</div>
              <c:choose>
                <c:when test="${weather.outdoorGood}">
                  <span class="badge bg-success fs-6">야외활동 적합</span>
                </c:when>
                <c:otherwise>
                  <span class="badge bg-secondary fs-6">야외활동 비추천 · 실내 추천</span>
                </c:otherwise>
              </c:choose>
              <div class="mt-3">
                <a class="btn btn-outline-primary btn-sm"
                   href="${pageContext.request.contextPath}/spots.do?area=${weather.areaCode}">
                  이 지역 여행지 보기
                </a>
              </div>
            </c:when>
            <c:otherwise>
              <h5 class="card-title">날씨 정보</h5>
              <p class="text-muted mb-0">저장된 날씨 데이터가 없습니다.<br>
                로그인 후 <strong>API 데이터 동기화</strong>를 실행하거나 샘플 데이터를 넣어 주세요.</p>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>

    <%-- 중앙/우측: 랜덤 추천 축제 --%>
    <div class="col-md-8">
      <h4 class="mb-3">🎉 진행 중이거나 곧 열리는 축제</h4>
      <c:choose>
        <c:when test="${empty festivals}">
          <div class="alert alert-light border">추천할 축제가 없습니다. 데이터를 동기화해 주세요.</div>
        </c:when>
        <c:otherwise>
          <div class="row row-cols-1 row-cols-md-3 g-3">
            <c:forEach var="fs" items="${festivals}">
              <div class="col">
                <div class="card h-100 shadow-sm spot-card">
                  <img src="${fn:escapeXml(fs.displayImage)}" onerror="this.onerror=null;this.src='images/no-image.svg';" class="card-img-top" alt="<c:out value='${fs.title}'/>">
                  <div class="card-body">
                    <span class="badge ${fs.statusCode == 'ONGOING' ? 'bg-danger' : 'bg-info text-dark'} mb-2">
                      <c:out value="${fs.status}" />
                    </span>
                    <h6 class="card-title"><c:out value="${fs.title}" /></h6>
                    <p class="card-text small text-muted mb-1">📅 <c:out value="${fs.period}" /></p>
                    <p class="card-text small text-muted mb-0">📍 <c:out value="${fs.addr}" /></p>
                  </div>
                </div>
              </div>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</div>

<footer class="container text-center py-4">TOUR Calendar · 날씨 기반 국내 여행지·축제 플래너</footer>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

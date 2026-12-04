<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<fmt:setLocale value="ko_KR" />
<c:if test="${empty requestScope.loaded}">
  <jsp:forward page="/schedule.do" />
</c:if>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>내 여행 일정 - TOUR Calendar</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
<jsp:include page="Header.jsp" />

<div class="container">
  <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h4 class="mb-0">🗓️ 나의 여행 일정</h4>
    <div class="btn-group" role="group" aria-label="보기 선택">
      <a class="btn btn-sm ${favOnly ? 'btn-outline-primary' : 'btn-primary'}"
         href="${pageContext.request.contextPath}/schedule.do">전체 일정</a>
      <a class="btn btn-sm ${favOnly ? 'btn-primary' : 'btn-outline-primary'}"
         href="${pageContext.request.contextPath}/schedule.do?fav=Y">⭐ 즐겨찾기만</a>
    </div>
  </div>

  <c:if test="${not empty errorMsg}">
    <div class="alert alert-danger"><c:out value="${errorMsg}" /></div>
  </c:if>

  <c:choose>
    <c:when test="${empty schedules}">
      <div class="alert alert-light border text-center py-5">
        등록된 일정이 없습니다. <a href="${pageContext.request.contextPath}/main.jsp">여행지 탐색</a>에서 일정에 담아 보세요.
      </div>
    </c:when>
    <c:otherwise>
      <div class="row g-3">
        <c:forEach var="sc" items="${schedules}">
          <div class="col-12">
            <div class="card shadow-sm">
              <div class="card-body">
                <div class="row g-3 align-items-center">
                  <div class="col-auto">
                    <img class="schedule-thumb" src="${fn:escapeXml(sc.spot.displayImage)}" onerror="this.onerror=null;this.src='images/no-image.svg';" alt="<c:out value='${sc.spot.title}'/>">
                  </div>
                  <div class="col">
                    <div class="d-flex flex-wrap align-items-center gap-1 mb-1">
                      <span class="badge ${sc.DDay < 0 ? 'bg-secondary' : (sc.DDay == 0 ? 'bg-danger' : 'bg-primary')}">
                        <c:out value="${sc.DDayText}" />
                      </span>
                      <span class="badge ${sc.spot.spotType == 'INDOOR' ? 'bg-dark' : 'bg-success'}"><c:out value="${sc.spot.spotTypeLabel}" /></span>
                      <c:if test="${sc.spot.festival}">
                        <span class="badge bg-warning text-dark">축제 <c:out value="${sc.spot.status}" /></span>
                      </c:if>
                      <c:if test="${sc.favorite}"><span title="즐겨찾기">⭐</span></c:if>
                    </div>
                    <h6 class="mb-1"><c:out value="${sc.spot.title}" /></h6>
                    <div class="small text-muted">
                      📍 <c:out value="${sc.spot.areaName}" /> · <c:out value="${sc.spot.addr}" /><br>
                      📅 방문 예정일 <fmt:formatDate value="${sc.visitDate}" pattern="yyyy-MM-dd (E)" />
                    </div>
                    <c:if test="${not empty sc.memo}">
                      <div class="small mt-1">📝 <c:out value="${sc.memo}" /></div>
                    </c:if>
                    <c:if test="${not empty sc.weather}">
                      <div class="small mt-1">
                        <c:out value="${sc.weather.skyIcon}" />
                        <c:out value="${sc.spot.areaName}" /> 현재 날씨:
                        <c:out value="${sc.weather.skyCondition}" />,
                        <fmt:formatNumber value="${sc.weather.temperature}" maxFractionDigits="1" />℃,
                        강수확률 ${sc.weather.pop}%
                      </div>
                    </c:if>
                    <c:if test="${not empty sc.weatherWarning}">
                      <div class="small text-danger mt-1">⚠️ <c:out value="${sc.weatherWarning}" /></div>
                    </c:if>
                  </div>
                  <div class="col-12 col-md-auto d-flex gap-2">
                    <form method="post" action="${pageContext.request.contextPath}/schedule.do">
                      <input type="hidden" name="action" value="toggleFav">
                      <input type="hidden" name="scheduleId" value="${sc.scheduleId}">
                      <button type="submit" class="btn btn-outline-warning btn-sm">${sc.favorite ? '⭐ 해제' : '☆ 즐겨찾기'}</button>
                    </form>
                    <button type="button" class="btn btn-outline-primary btn-sm btn-edit"
                            data-id="${sc.scheduleId}"
                            data-title="${fn:escapeXml(sc.spot.title)}"
                            data-date="<fmt:formatDate value='${sc.visitDate}' pattern='yyyy-MM-dd'/>"
                            data-memo="${fn:escapeXml(sc.memo)}"
                            data-fav="${sc.favorite ? 'Y' : ''}"
                            data-bs-toggle="modal" data-bs-target="#editModal">수정</button>
                    <form method="post" action="${pageContext.request.contextPath}/schedule.do"
                          onsubmit="return confirm('이 일정을 삭제할까요?');">
                      <input type="hidden" name="action" value="delete">
                      <input type="hidden" name="scheduleId" value="${sc.scheduleId}">
                      <button type="submit" class="btn btn-outline-danger btn-sm">삭제</button>
                    </form>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<%-- 일정 수정 모달 --%>
<div class="modal fade" id="editModal" tabindex="-1" aria-labelledby="editModalLabel" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <form class="modal-content" method="post" action="${pageContext.request.contextPath}/schedule.do">
      <input type="hidden" name="action" value="update">
      <input type="hidden" name="scheduleId" id="editScheduleId">
      <div class="modal-header">
        <h5 class="modal-title" id="editModalLabel">일정 수정</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
      </div>
      <div class="modal-body">
        <p class="fw-semibold" id="editTitle"></p>
        <div class="mb-3">
          <label for="editVisitDate" class="form-label">방문 예정일</label>
          <input type="date" class="form-control" id="editVisitDate" name="visitDate" required>
        </div>
        <div class="mb-3">
          <label for="editMemo" class="form-label">메모</label>
          <input type="text" class="form-control" id="editMemo" name="memo" maxlength="255">
        </div>
        <div class="form-check">
          <input class="form-check-input" type="checkbox" name="favorite" value="Y" id="editFavorite">
          <label class="form-check-label" for="editFavorite">즐겨찾기</label>
        </div>
      </div>
      <div class="modal-footer">
        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">취소</button>
        <button type="submit" class="btn btn-primary">수정 저장</button>
      </div>
    </form>
  </div>
</div>

<footer class="container text-center py-4">TOUR Calendar · 날씨 기반 국내 여행지·축제 플래너</footer>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
  document.querySelectorAll('.btn-edit').forEach(function (btn) {
    btn.addEventListener('click', function () {
      document.getElementById('editScheduleId').value = btn.dataset.id;
      document.getElementById('editTitle').textContent = btn.dataset.title;
      document.getElementById('editVisitDate').value = btn.dataset.date;
      document.getElementById('editMemo').value = btn.dataset.memo;
      document.getElementById('editFavorite').checked = btn.dataset.fav === 'Y';
    });
  });
</script>
</body>
</html>
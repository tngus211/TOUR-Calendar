<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:if test="${empty requestScope.loaded}">
  <jsp:forward page="/spots.do" />
</c:if>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>여행지 탐색 - TOUR Calendar</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
<jsp:include page="Header.jsp" />

<div class="container">
  <c:if test="${not empty errorMsg}">
    <div class="alert alert-danger"><c:out value="${errorMsg}" /></div>
  </c:if>

  <%-- 검색/필터/정렬 --%>
  <form class="card card-body shadow-sm mb-3" method="get" action="${pageContext.request.contextPath}/spots.do">
    <div class="row g-2 align-items-end">
      <div class="col-6 col-md-2">
        <label class="form-label small mb-1">지역</label>
        <select name="area" class="form-select form-select-sm">
          <option value="ALL" ${f.area == 'ALL' ? 'selected' : ''}>전체 지역</option>
          <c:forEach var="a" items="${areas}">
            <option value="${a.code}" ${f.area == a.code ? 'selected' : ''}><c:out value="${a.name}" /></option>
          </c:forEach>
        </select>
      </div>
      <div class="col-6 col-md-2">
        <label class="form-label small mb-1">구분</label>
        <select name="type" class="form-select form-select-sm">
          <option value="ALL" ${f.type == 'ALL' ? 'selected' : ''}>전체</option>
          <option value="SPOT" ${f.type == 'SPOT' ? 'selected' : ''}>관광지</option>
          <option value="FESTIVAL" ${f.type == 'FESTIVAL' ? 'selected' : ''}>축제</option>
        </select>
      </div>
      <div class="col-6 col-md-2">
        <label class="form-label small mb-1">테마</label>
        <select name="theme" class="form-select form-select-sm">
          <option value="ALL" ${f.theme == 'ALL' ? 'selected' : ''}>실내/야외 전체</option>
          <option value="INDOOR" ${f.theme == 'INDOOR' ? 'selected' : ''}>실내</option>
          <option value="OUTDOOR" ${f.theme == 'OUTDOOR' ? 'selected' : ''}>야외</option>
        </select>
      </div>
      <div class="col-6 col-md-2">
        <label class="form-label small mb-1">진행 상태(축제)</label>
        <select name="status" class="form-select form-select-sm">
          <option value="ALL" ${f.status == 'ALL' ? 'selected' : ''}>전체</option>
          <option value="ONGOING" ${f.status == 'ONGOING' ? 'selected' : ''}>[진행중]</option>
          <option value="UPCOMING" ${f.status == 'UPCOMING' ? 'selected' : ''}>[예정]</option>
          <option value="ENDED" ${f.status == 'ENDED' ? 'selected' : ''}>[종료]</option>
        </select>
      </div>
      <div class="col-6 col-md-2">
        <label class="form-label small mb-1">정렬</label>
        <select name="sort" class="form-select form-select-sm">
          <option value="recommend" ${f.sort == 'recommend' ? 'selected' : ''}>날씨 추천순</option>
          <option value="latest" ${f.sort == 'latest' ? 'selected' : ''}>최신순</option>
          <option value="name" ${f.sort == 'name' ? 'selected' : ''}>이름순</option>
          <option value="deadline" ${f.sort == 'deadline' ? 'selected' : ''}>마감임박순</option>
        </select>
      </div>
      <div class="col-6 col-md-2">
        <div class="form-check mb-2">
          <input class="form-check-input" type="checkbox" name="fit" value="Y" id="fitCheck" ${f.fit == 'Y' ? 'checked' : ''}>
          <label class="form-check-label small" for="fitCheck">날씨 맞춤만 보기</label>
        </div>
      </div>
      <div class="col-12 col-md-10">
        <input type="text" name="q" class="form-control form-control-sm" maxlength="50"
               placeholder="이름 또는 주소로 검색" value="<c:out value='${f.q}'/>">
      </div>
      <div class="col-12 col-md-2 d-grid">
        <button type="submit" class="btn btn-primary btn-sm">검색</button>
      </div>
    </div>
  </form>

  <%-- 날씨 기반 추천 배너 --%>
  <c:choose>
    <c:when test="${not empty weather}">
      <div class="alert ${recommendedType == 'INDOOR' ? 'alert-secondary' : 'alert-success'} d-flex flex-wrap align-items-center gap-2">
        <span class="fs-4"><c:out value="${weather.skyIcon}" /></span>
        <span>
          <strong><c:out value="${weather.areaName}" /></strong> 현재
          <c:out value="${weather.skyCondition}" />,
          <fmt:formatNumber value="${weather.temperature}" maxFractionDigits="1" />℃,
          강수확률 ${weather.pop}% →
          <strong>${recommendedType == 'INDOOR' ? '실내 관광지·행사를 추천해요' : '야외 명소·축제를 추천해요'}</strong>
        </span>
      </div>
    </c:when>
    <c:when test="${f.area != 'ALL'}">
      <div class="alert alert-light border">선택한 지역의 날씨 데이터가 없어 날씨 추천을 표시하지 않습니다.</div>
    </c:when>
  </c:choose>

  <div class="mb-2 text-muted small">검색 결과 ${totalCount}건</div>

  <c:choose>
    <c:when test="${empty spots}">
      <div class="alert alert-light border text-center py-5">조건에 맞는 관광지/축제가 없습니다.</div>
    </c:when>
    <c:otherwise>
      <div class="row row-cols-1 row-cols-sm-2 row-cols-lg-3 row-cols-xl-4 g-3">
        <c:forEach var="spot" items="${spots}">
          <div class="col">
            <div class="card h-100 shadow-sm spot-card">
              <img src="${fn:escapeXml(spot.displayImage)}" onerror="this.onerror=null;this.src='images/no-image.svg';" class="card-img-top" alt="<c:out value='${spot.title}'/>">
              <div class="card-body d-flex flex-column">
                <div class="mb-2 d-flex flex-wrap gap-1">
                  <span class="badge ${spot.festival ? 'bg-warning text-dark' : 'bg-primary'}"><c:out value="${spot.contentTypeLabel}" /></span>
                  <span class="badge ${spot.spotType == 'INDOOR' ? 'bg-dark' : 'bg-success'}"><c:out value="${spot.spotTypeLabel}" /></span>
                  <c:if test="${spot.festival}">
                    <span class="badge ${spot.statusCode == 'ONGOING' ? 'bg-danger' : (spot.statusCode == 'UPCOMING' ? 'bg-info text-dark' : 'bg-secondary')}">
                      <c:out value="${spot.status}" />
                    </span>
                  </c:if>
                  <c:if test="${spot.recommended}">
                    <span class="badge bg-success-subtle text-success-emphasis border border-success-subtle">👍 날씨 추천</span>
                  </c:if>
                </div>
                <h6 class="card-title"><c:out value="${spot.title}" /></h6>
                <p class="card-text small text-muted mb-1">📍 <c:out value="${spot.areaName}" /> · <c:out value="${spot.addr}" /></p>
                <c:if test="${spot.festival}">
                  <p class="card-text small text-muted mb-2">📅 <c:out value="${spot.period}" /></p>
                </c:if>
                <div class="mt-auto">
                  <c:choose>
                    <c:when test="${empty sessionScope.loginMember}">
                      <button type="button" class="btn btn-outline-primary btn-sm w-100"
                              onclick="alert('로그인이 필요한 기능입니다. 로그인 페이지로 이동합니다.'); location.href='${pageContext.request.contextPath}/login.jsp';">
                        일정에 담기
                      </button>
                    </c:when>
                    <c:otherwise>
                      <button type="button" class="btn btn-primary btn-sm w-100 btn-add"
                              data-spot-id="${spot.spotId}" data-title="${fn:escapeXml(spot.title)}"
                              data-bs-toggle="modal" data-bs-target="#addModal">
                        일정에 담기
                      </button>
                    </c:otherwise>
                  </c:choose>
                </div>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>

  <%-- 페이징 --%>
  <c:if test="${totalPages > 1}">
    <c:set var="pBegin" value="${curPage - 4 < 1 ? 1 : curPage - 4}" />
    <c:set var="pEnd" value="${curPage + 4 > totalPages ? totalPages : curPage + 4}" />
    <nav class="mt-4" aria-label="페이지 이동">
      <ul class="pagination justify-content-center flex-wrap">
        <c:forEach var="p" begin="${pBegin}" end="${pEnd}">
          <c:url var="pageUrl" value="/spots.do">
            <c:param name="area" value="${f.area}" />
            <c:param name="type" value="${f.type}" />
            <c:param name="theme" value="${f.theme}" />
            <c:param name="status" value="${f.status}" />
            <c:param name="sort" value="${f.sort}" />
            <c:param name="fit" value="${f.fit}" />
            <c:param name="q" value="${f.q}" />
            <c:param name="page" value="${p}" />
          </c:url>
          <li class="page-item ${p == curPage ? 'active' : ''}">
            <a class="page-link" href="${pageUrl}">${p}</a>
          </li>
        </c:forEach>
      </ul>
    </nav>
  </c:if>
</div>

<%-- 일정 담기 모달 (로그인 상태에서만 사용) --%>
<c:if test="${not empty sessionScope.loginMember}">
  <div class="modal fade" id="addModal" tabindex="-1" aria-labelledby="addModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
      <form class="modal-content" method="post" action="${pageContext.request.contextPath}/schedule.do">
        <input type="hidden" name="action" value="add">
        <input type="hidden" name="spotId" id="addSpotId">
        <div class="modal-header">
          <h5 class="modal-title" id="addModalLabel">일정에 담기</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
        </div>
        <div class="modal-body">
          <p class="fw-semibold" id="addSpotTitle"></p>
          <div class="mb-3">
            <label for="addVisitDate" class="form-label">방문 예정일</label>
            <input type="date" class="form-control" id="addVisitDate" name="visitDate" required>
          </div>
          <div class="mb-3">
            <label for="addMemo" class="form-label">메모</label>
            <input type="text" class="form-control" id="addMemo" name="memo" maxlength="255" placeholder="예) 친구와 함께, 점심은 근처 식당">
          </div>
          <div class="form-check">
            <input class="form-check-input" type="checkbox" name="favorite" value="Y" id="addFavorite" checked>
            <label class="form-check-label" for="addFavorite">즐겨찾기에도 추가</label>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">취소</button>
          <button type="submit" class="btn btn-primary">저장</button>
        </div>
      </form>
    </div>
  </div>
</c:if>

<footer class="container text-center py-4">TOUR Calendar · 날씨 기반 국내 여행지·축제 플래너</footer>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
  (function () {
    const dateInput = document.getElementById('addVisitDate');
    if (!dateInput) return; // 비로그인 상태에서는 모달이 없음

    const t = new Date();
    const today = t.getFullYear() + '-' + String(t.getMonth() + 1).padStart(2, '0') + '-' + String(t.getDate()).padStart(2, '0');
    dateInput.min = today;

    document.querySelectorAll('.btn-add').forEach(function (btn) {
      btn.addEventListener('click', function () {
        document.getElementById('addSpotId').value = btn.dataset.spotId;
        document.getElementById('addSpotTitle').textContent = btn.dataset.title;
        dateInput.value = today;
        document.getElementById('addMemo').value = '';
        document.getElementById('addFavorite').checked = true;
      });
    });
  })();
</script>
</body>
</html>
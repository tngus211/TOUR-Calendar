<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 공통 상단 네비게이션: 모든 페이지에서 <jsp:include page="Header.jsp" /> 로 포함 --%>
<nav class="navbar navbar-expand-md navbar-dark bg-primary mb-3">
  <div class="container">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/first.jsp">TOUR Calendar</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu"
            aria-controls="navMenu" aria-expanded="false" aria-label="메뉴 열기">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="navMenu">
      <div class="ms-auto d-flex flex-wrap align-items-center gap-2 py-2 py-md-0">
        <c:choose>
          <c:when test="${empty sessionScope.loginMember}">
            <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/login.jsp">로그인</a>
            <a class="btn btn-light btn-sm" href="${pageContext.request.contextPath}/signfor.jsp">회원가입</a>
          </c:when>
          <c:otherwise>
            <span class="navbar-text text-white me-2">
              <c:out value="${sessionScope.loginMember.memberName}" />님 환영합니다
            </span>
            <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/main.jsp">여행지 탐색/일정관리</a>
            <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/schedule.jsp">내 일정</a>
            <form class="d-inline" method="post" action="${pageContext.request.contextPath}/apiSync.do"
                  onsubmit="return confirm('외부 API에서 날씨/관광지/축제 데이터를 수집해 DB에 저장합니다. 계속할까요?');">
              <button type="submit" class="btn btn-warning btn-sm">API 데이터 동기화</button>
            </form>
            <a class="btn btn-light btn-sm" href="${pageContext.request.contextPath}/logout.do">로그아웃</a>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</nav>

<%-- 서블릿이 session 에 담아 둔 1회성 안내 메시지 --%>
<c:if test="${not empty sessionScope.flashMsg}">
  <div class="container">
    <div class="alert alert-info alert-dismissible fade show" role="alert">
      <c:out value="${sessionScope.flashMsg}" />
      <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="닫기"></button>
    </div>
  </div>
  <c:remove var="flashMsg" scope="session" />
</c:if>

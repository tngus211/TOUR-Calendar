<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty sessionScope.loginMember}">
  <c:redirect url="/first.jsp" />
</c:if>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Login - TOUR Calendar</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
<jsp:include page="Header.jsp" />

<div class="container">
  <div class="card shadow-sm auth-card">
    <div class="card-body p-4">
      <h3 class="card-title text-center mb-4">Login</h3>
      <form id="loginForm" method="post" action="${pageContext.request.contextPath}/login.do" novalidate>
        <div class="mb-3">
          <label for="memberId" class="form-label">ID</label>
          <input type="text" class="form-control" id="memberId" name="memberId" maxlength="50"
                 autocomplete="username" placeholder="영문, 숫자" required>
          <div id="idMsg" class="msg-invalid"></div>
        </div>
        <div class="mb-3">
          <label for="memberPw" class="form-label">PW</label>
          <input type="password" class="form-control" id="memberPw" name="memberPw" maxlength="50"
                 autocomplete="current-password" placeholder="영문, 숫자, 특수기호" required>
          <div id="pwMsg" class="msg-invalid"></div>
        </div>
        <div class="d-flex gap-2">
          <button type="submit" class="btn btn-primary flex-fill">확인</button>
          <button type="button" class="btn btn-outline-secondary flex-fill"
                  onclick="location.href='${pageContext.request.contextPath}/first.jsp'">취소</button>
        </div>
      </form>
    </div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/validate.js"></script>
<script>
  const idInput = document.getElementById('memberId');
  const pwInput = document.getElementById('memberPw');
  TourValidate.bindId(idInput, document.getElementById('idMsg'));
  TourValidate.bindPw(pwInput, document.getElementById('pwMsg'));

  document.getElementById('loginForm').addEventListener('submit', function (e) {
    if (!TourValidate.isValidId(idInput.value)) {
      e.preventDefault();
      alert(TourValidate.ID_MESSAGE);
      idInput.focus();
    } else if (!TourValidate.isValidPw(pwInput.value)) {
      e.preventDefault();
      alert(TourValidate.PW_MESSAGE);
      pwInput.focus();
    }
  });
</script>
</body>
</html>

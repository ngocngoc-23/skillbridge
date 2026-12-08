<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html><html lang="vi"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Lỗi - SkillBridge</title>
<link rel="stylesheet" href="${ctx}/assets/css/style.css"></head>
<body><div class="panel" style="max-width:480px;margin:80px auto;text-align:center"><h1>Rất tiếc, đã có lỗi</h1>
<p>Trang bạn yêu cầu không tồn tại hoặc đã xảy ra sự cố. Vui lòng thử lại.</p>
<a class="btn btn-orange" href="${ctx}/home">Về trang chủ</a></div></body></html>

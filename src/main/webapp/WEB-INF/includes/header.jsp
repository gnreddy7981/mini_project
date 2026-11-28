<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${empty pageTitle ? 'Student Profiles' : pageTitle}"/> | ExamReg</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="${pageContext.request.contextPath}/js/app.js" defer></script>
</head>
<body>
<header class="topbar">
    <c:choose>
        <c:when test="${not empty sessionScope.admin}">
            <a class="brand" href="${pageContext.request.contextPath}/admin/dashboard">Student Profiles <span>Admin</span></a>
            <nav>
                <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
                <a href="${pageContext.request.contextPath}/admin/dbcheck">DB Check</a>
                <a href="${pageContext.request.contextPath}/admin/logout" class="btn-link">Logout</a>
            </nav>
        </c:when>
        <c:when test="${not empty sessionScope.student}">
            <a class="brand" href="${pageContext.request.contextPath}/student/profile">Student Profiles</a>
            <nav>
                <a href="${pageContext.request.contextPath}/student/profile">My profile</a>
                <span class="nav-user">Hi, <c:out value="${sessionScope.student.name}"/></span>
                <a href="${pageContext.request.contextPath}/student/logout" class="btn-link">Logout</a>
            </nav>
        </c:when>
        <c:otherwise>
            <a class="brand" href="${pageContext.request.contextPath}/">Student Profiles</a>
            <nav>
                <a href="${pageContext.request.contextPath}/student/register">Student registration</a>
                <a href="${pageContext.request.contextPath}/student/login">Student login</a>
                <a href="${pageContext.request.contextPath}/admin/login">Admin login</a>
            </nav>
        </c:otherwise>
    </c:choose>
</header>
<main class="container">
<c:if test="${not empty sessionScope.flash}">
    <div class="alert success" role="status"><c:out value="${sessionScope.flash}"/></div>
    <c:remove var="flash" scope="session"/>
</c:if>
<c:if test="${not empty error}">
    <div class="alert error" role="alert"><c:out value="${error}"/></div>
</c:if>
<c:if test="${not empty success}">
    <div class="alert success" role="status"><c:out value="${success}"/></div>
</c:if>

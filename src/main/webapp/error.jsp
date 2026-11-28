<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Error" scope="request"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<section class="card form-card center">
    <h1>
        <c:choose>
            <c:when test="${databaseSetupRequired}">Database setup required</c:when>
            <c:when test="${pageContext.errorData.statusCode == 404}">Page not found</c:when>
            <c:when test="${pageContext.errorData.statusCode == 403}">Access denied</c:when>
            <c:otherwise>Something went wrong</c:otherwise>
        </c:choose>
    </h1>
    <p class="muted">The page you requested could not be shown. Please go back and try again.</p>
    <a class="btn" href="${pageContext.request.contextPath}/">Go to home</a>
</section>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

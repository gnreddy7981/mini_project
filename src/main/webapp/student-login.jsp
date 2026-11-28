<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Login" scope="request"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<section class="card form-card">
    <h1>Student login</h1>
    <form action="${pageContext.request.contextPath}/student/login" method="post" class="needs-validation" novalidate>
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" required maxlength="150"
               autocomplete="username" value="<c:out value='${email}'/>">

        <label for="password">Password</label>
        <input type="password" id="password" name="password" required autocomplete="current-password">

        <button type="submit" class="btn btn-block">Log in</button>
    </form>
    <p class="muted center">New student? <a href="${pageContext.request.contextPath}/student/register">Register online</a></p>
</section>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Login" scope="request"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<section class="card form-card">
    <h1>Admin login</h1>
    <form action="${pageContext.request.contextPath}/admin/login" method="post" class="needs-validation" novalidate>
        <label for="username">Username</label>
        <input type="text" id="username" name="username" required value="<c:out value='${username}'/>" autocomplete="username">

        <label for="password">Password</label>
        <input type="password" id="password" name="password" required autocomplete="current-password">

        <button type="submit" class="btn btn-block">Log in</button>
    </form>
</section>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

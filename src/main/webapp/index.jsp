<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Profiles" scope="request"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<section class="hero">
    <h1>Student Profile Management</h1>
    <p>Register online and manage student names, email addresses, branches, and courses.</p>
    <div class="hero-actions">
        <a class="btn" href="${pageContext.request.contextPath}/student/register">Student registration</a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/student/login">Student login</a>
        <a class="btn" href="${pageContext.request.contextPath}/admin/login">Admin login</a>
    </div>
</section>

<section class="grid-3">
    <div class="card"><h3>Student ID</h3><p>Each profile receives a unique ID automatically.</p></div>
    <div class="card"><h3>Academic details</h3><p>Store the student's branch and course.</p></div>
    <div class="card"><h3>Student accounts</h3><p>Students register and sign in to view their own profile.</p></div>
</section>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

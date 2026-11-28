<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Registration" scope="request"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<section class="card form-card wide">
    <h1>Student registration</h1>
    <form action="${pageContext.request.contextPath}/student/register" method="post" class="needs-validation" novalidate>
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">

        <label for="name">Name</label>
        <input type="text" id="name" name="name" required minlength="2" maxlength="100"
               value="<c:out value='${formStudent.name}'/>">

        <label for="email">Email</label>
        <input type="email" id="email" name="email" required maxlength="150"
               autocomplete="email" value="<c:out value='${formStudent.email}'/>">

        <div class="row">
            <div>
                <label for="branch">Branch</label>
                <select id="branch" name="branch" required>
                    <option value="">Select branch</option>
                    <c:forEach var="branch" items="${branches}">
                        <option value="${branch}" ${formStudent.branch == branch ? 'selected' : ''}><c:out value="${branch}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label for="course">Course</label>
                <input type="text" id="course" name="course" required minlength="2" maxlength="100"
                       placeholder="e.g. Bachelor of Computer Applications"
                       value="<c:out value='${formStudent.course}'/>">
            </div>
        </div>

        <label for="password">Password</label>
        <input type="password" id="password" name="password" required minlength="8" maxlength="72"
               autocomplete="new-password" pattern="(?=.*[A-Za-z])(?=.*\d).{8,72}">

        <label for="confirmPassword">Confirm password</label>
        <input type="password" id="confirmPassword" name="confirmPassword" required minlength="8" maxlength="72"
               autocomplete="new-password">

        <button type="submit" class="btn btn-block">Create student account</button>
    </form>
    <p class="muted center">Already registered? <a href="${pageContext.request.contextPath}/student/login">Student login</a></p>
</section>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

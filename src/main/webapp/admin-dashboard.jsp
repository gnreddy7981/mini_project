<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Profiles" scope="request"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Student profile management</h1>

<section class="card form-card wide">
    <h2>${formStudent.id > 0 ? 'Edit student profile' : 'Add a student profile'}</h2>
    <form action="${pageContext.request.contextPath}/admin/dashboard" method="post" class="needs-validation" novalidate>
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <c:if test="${formStudent.id > 0}">
            <input type="hidden" name="id" value="${formStudent.id}">
        </c:if>

        <label for="name">Name</label>
        <input type="text" id="name" name="name" required minlength="2" maxlength="100"
               value="<c:out value='${formStudent.name}'/>">

        <label for="email">Email</label>
        <input type="email" id="email" name="email" required maxlength="150"
               value="<c:out value='${formStudent.email}'/>">

        <label for="branch">Branch</label>
        <select id="branch" name="branch" required>
            <option value="">Select branch</option>
            <c:forEach var="branch" items="${branches}">
                <option value="${branch}" ${formStudent.branch == branch ? 'selected' : ''}><c:out value="${branch}"/></option>
            </c:forEach>
        </select>

        <h3>Registered courses and scores</h3>
        <small class="muted">Enter scores from 0 to 100 when available. Average and qualification are shown after every course has a score.</small>
        <div id="courseRows">
            <c:choose>
                <c:when test="${not empty formStudent.courses}">
                    <c:forEach var="courseEntry" items="${formStudent.courses}" varStatus="status">
                        <div class="row course-score-row">
                            <div>
                                <label for="courseName${status.index}">Course</label>
                                <input type="text" id="courseName${status.index}" name="courseName" required minlength="2" maxlength="100"
                                       value="<c:out value='${courseEntry.course}'/>">
                            </div>
                            <div>
                                <label for="courseScore${status.index}">Score (%)</label>
                                <input type="number" id="courseScore${status.index}" name="courseScore" min="0" max="100" step="0.01"
                                       value="<c:out value='${courseEntry.score}'/>">
                                <button type="button" class="btn btn-small btn-secondary remove-course">Remove</button>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <div class="row course-score-row">
                        <div>
                            <label for="courseName0">Course</label>
                            <input type="text" id="courseName0" name="courseName" required minlength="2" maxlength="100"
                                   value="<c:out value='${formStudent.course}'/>">
                        </div>
                        <div>
                            <label for="courseScore0">Score (%)</label>
                            <input type="number" id="courseScore0" name="courseScore" min="0" max="100" step="0.01">
                            <button type="button" class="btn btn-small btn-secondary remove-course">Remove</button>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
        <button type="button" id="addCourse" class="btn btn-small btn-secondary">Add another course</button>

            <label for="newPassword">Student login password (optional)</label>
            <input type="password" id="newPassword" name="newPassword" minlength="8" maxlength="72"
                       autocomplete="new-password" placeholder="Leave blank to keep the current password">
            <small class="muted">Set a password for this student or reset it. Use at least 8 characters with a letter and a number.</small>

        <button type="submit" class="btn">${formStudent.id > 0 ? 'Save changes' : 'Add student'}</button>
        <c:if test="${formStudent.id > 0}">
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">Cancel</a>
        </c:if>
    </form>
</section>

<section class="card">
    <div class="card-head">
        <h2>Student records (<c:out value="${students.size()}"/>)</h2>
        <input type="search" class="table-filter" data-target="#studentsTable" placeholder="Search students...">
    </div>
    <div class="table-wrap">
        <table id="studentsTable">
            <thead><tr><th>Student ID</th><th>Name</th><th>Email</th><th>Branch</th><th>Registered courses</th><th>Average score</th><th>Performance</th><th>Qualification</th><th>Actions</th></tr></thead>
            <tbody>
            <c:forEach var="student" items="${students}">
                <tr>
                    <td><c:out value="${student.id}"/></td>
                    <td><c:out value="${student.name}"/></td>
                    <td><c:out value="${student.email}"/></td>
                    <td><c:out value="${student.branch}"/></td>
                    <td>
                        <ul class="plain-list">
                            <c:forEach var="courseEntry" items="${student.courses}">
                                <li><c:out value="${courseEntry.course}"/> -
                                    <c:choose>
                                        <c:when test="${courseEntry.score != null}"><c:out value="${courseEntry.score}"/>%</c:when>
                                        <c:otherwise>Score not entered</c:otherwise>
                                    </c:choose>
                                </li>
                            </c:forEach>
                        </ul>
                    </td>
                    <td><c:choose><c:when test="${student.averageScore != null}"><c:out value="${student.averageScore}"/>%</c:when><c:otherwise>-</c:otherwise></c:choose></td>
                    <td><c:out value="${student.performance}"/></td>
                    <td><c:out value="${student.qualificationStatus}"/></td>
                    <td><a class="btn btn-small btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard?edit=${student.id}">Edit</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty students}">
                <tr><td colspan="9" class="muted">No student profiles yet.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

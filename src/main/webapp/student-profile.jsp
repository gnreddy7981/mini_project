<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Student Profile" scope="request"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<section class="card form-card wide">
    <h1><c:out value="${studentProfile.name}"/></h1>
    <dl>
        <dt>Student ID</dt>
        <dd><c:out value="${studentProfile.id}"/></dd>
        <dt>Email</dt>
        <dd><c:out value="${studentProfile.email}"/></dd>
        <dt>Branch</dt>
        <dd><c:out value="${studentProfile.branch}"/></dd>
        <dt>Registered courses and scores</dt>
        <dd>
            <ul class="plain-list">
                <c:forEach var="courseEntry" items="${studentProfile.courses}">
                    <li><c:out value="${courseEntry.course}"/> -
                        <c:choose>
                            <c:when test="${courseEntry.score != null}"><c:out value="${courseEntry.score}"/>%</c:when>
                            <c:otherwise>Score not entered</c:otherwise>
                        </c:choose>
                    </li>
                </c:forEach>
            </ul>
        </dd>
        <dt>Average score</dt>
        <dd><c:choose><c:when test="${studentProfile.averageScore != null}"><c:out value="${studentProfile.averageScore}"/>%</c:when><c:otherwise>Not graded</c:otherwise></c:choose></dd>
        <dt>Performance</dt>
        <dd><c:out value="${studentProfile.performance}"/></dd>
        <dt>Qualification</dt>
        <dd><c:out value="${studentProfile.qualificationStatus}"/></dd>
    </dl>
</section>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

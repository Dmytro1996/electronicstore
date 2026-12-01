<%-- 
    Document   : login-form
    Created on : 22 січ. 2021, 21:44:22
    Author     : dmytr
--%>

<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<sec:authorize access="!isAuthenticated()">
    <div class="loginButtonContainer" sec:authorize access="!isAuthenticated()">
          <form action="/oauth2/authorization/okta">
            <input type="submit" id="sign-in-btn" value="Sign in"/>
        </form>
    </div>
</sec:authorize>
<sec:authorize access="isAuthenticated()">
    <div id="logoutButtonContainer" sec:authorize access=isAuthenticated()">
        <form action="/logout">
            Hello,<sec:authentication property="principal.attributes[\"name\"]"/>
            <input type="submit" id="logoutButton" value="Logout"/>
        </form>
    </div>
</sec:authorize>

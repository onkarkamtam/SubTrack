<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>SubTrack | Create account</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body class="auth-body">
<div class="auth-shell">
    <section class="auth-aside">
        <a class="brand" href="/login">SubTrack<span>.</span></a>
        <div class="auth-pitch">
            <p class="eyebrow">SUBSCRIPTION CONTROL CENTER</p>
            <h2>Know exactly where your recurring money goes.</h2>
            <ul>
                <li><span>✓</span> Track every subscription in one place</li>
                <li><span>✓</span> Never miss an upcoming renewal</li>
                <li><span>✓</span> Keep a payment history per plan</li>
            </ul>
        </div>
        <div class="side-footer">SUBTRACK · STUDENT PROJECT</div>
    </section>
    <main class="auth-main">
        <section class="form-card auth-card">
            <p class="eyebrow">GET STARTED</p>
            <h1>Create your account</h1>
            <p class="muted">Your subscriptions and payments stay private to your account.</p>
            <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
            <form method="post" action="/register" class="data-form auth-form">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <label>Full name
                    <input name="fullName" type="text" required maxlength="100" autocomplete="name" placeholder="Your name" value="<c:out value='${fullName}'/>">
                </label>
                <label>Email address
                    <input name="email" type="email" required maxlength="150" autocomplete="username" placeholder="you@example.com" value="<c:out value='${email}'/>">
                </label>
                <label>Password
                    <input name="password" type="password" required minlength="8" maxlength="72" autocomplete="new-password" placeholder="At least 8 characters, letters and numbers">
                </label>
                <label>Confirm password
                    <input name="confirmPassword" type="password" required minlength="8" maxlength="72" autocomplete="new-password" placeholder="Repeat your password">
                </label>
                <button class="button primary auth-submit" type="submit">Create account</button>
            </form>
            <p class="auth-switch">Already registered? <a href="/login">Sign in</a></p>
        </section>
    </main>
</div>
</body>
</html>

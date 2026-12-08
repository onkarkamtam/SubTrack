<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>SubTrack | Sign in</title>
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
            <p class="eyebrow">WELCOME BACK</p>
            <h1>Sign in</h1>
            <p class="muted">Enter your account details to open your dashboard.</p>
            <c:if test="${not empty message}"><div class="alert"><c:out value="${message}"/></div></c:if>
            <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
            <form method="post" action="/login" class="data-form auth-form">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <label>Email address
                    <input name="email" type="email" required autofocus autocomplete="username" maxlength="150" placeholder="you@example.com">
                </label>
                <label>Password
                    <input name="password" type="password" required autocomplete="current-password" placeholder="Your password">
                </label>
                <button class="button primary auth-submit" type="submit">Sign in</button>
            </form>
            <p class="auth-switch">New to SubTrack? <a href="/register">Create an account</a></p>
        </section>
    </main>
</div>
</body>
</html>

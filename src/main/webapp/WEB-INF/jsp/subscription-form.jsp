<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>SubTrack | Subscription form</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="app-shell">
    <aside class="sidebar">
        <a class="brand" href="/">SubTrack<span>.</span></a>
        <div class="side-label">WORKSPACE</div>
        <a class="side-link" href="/">▦ &nbsp; Overview</a>
        <a class="side-link selected" href="/subscriptions/new">＋ &nbsp; Add subscription</a>
        <%@ include file="/WEB-INF/jsp/fragments/user-box.jspf" %>
        <div class="side-footer">SUBTRACK · STUDENT PROJECT</div>
    </aside>
    <main class="main-content">
        <header class="topbar"><div><a class="breadcrumb" href="/">Workspace / Overview</a> <span>/</span> <strong>Subscription</strong></div><a class="button secondary" href="/">← Back to dashboard</a></header>
        <div class="form-wrap">
            <section class="form-card">
                <p class="eyebrow">SUBSCRIPTION DETAILS</p>
                <h1><c:out value="${pageTitle}"/></h1>
                <p class="muted">Add the service details and renewal information below.</p>
                <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
                <form method="post" action="${formAction}" class="data-form"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <c:if test="${not empty subscription.id}"><input type="hidden" name="id" value="${subscription.id}"></c:if>
                    <div class="form-grid">
                        <label>Subscription name *
                            <input name="name" type="text" required maxlength="100" placeholder="e.g. Netflix" value="<c:out value='${subscription.name}'/>">
                        </label>
                        <label>Provider
                            <input name="provider" type="text" maxlength="100" placeholder="e.g. Netflix Inc." value="<c:out value='${subscription.provider}'/>">
                        </label>
                        <label>Category *
                            <select name="category" required>
                                <option value="">Choose category</option>
                                <option value="Entertainment" ${subscription.category == 'Entertainment' ? 'selected' : ''}>Entertainment</option>
                                <option value="Education" ${subscription.category == 'Education' ? 'selected' : ''}>Education</option>
                                <option value="Software" ${subscription.category == 'Software' ? 'selected' : ''}>Software</option>
                                <option value="Shopping" ${subscription.category == 'Shopping' ? 'selected' : ''}>Shopping</option>
                                <option value="Utilities" ${subscription.category == 'Utilities' ? 'selected' : ''}>Utilities</option>
                                <option value="Other" ${subscription.category == 'Other' ? 'selected' : ''}>Other</option>
                            </select>
                        </label>
                        <label>Amount ($) *
                            <input name="amount" type="number" min="0.01" step="0.01" required value="<c:if test='${subscription.amount > 0}'><fmt:formatNumber value='${subscription.amount}' minFractionDigits='2' maxFractionDigits='2' groupingUsed='false'/></c:if>">
                        </label>
                        <label>Billing cycle *
                            <select name="billingCycle" required>
                                <option value="Monthly" ${subscription.billingCycle == 'Monthly' ? 'selected' : ''}>Monthly</option>
                                <option value="Yearly" ${subscription.billingCycle == 'Yearly' ? 'selected' : ''}>Yearly</option>
                                <option value="Weekly" ${subscription.billingCycle == 'Weekly' ? 'selected' : ''}>Weekly</option>
                            </select>
                        </label>
                        <label>Next renewal date
                            <input name="nextBillingDate" type="date" value="${subscription.nextBillingDate}">
                        </label>
                        <label>Status
                            <select name="status">
                                <option value="Active" ${subscription.status == 'Active' || empty subscription.status ? 'selected' : ''}>Active</option>
                                <option value="Cancelled" ${subscription.status == 'Cancelled' ? 'selected' : ''}>Cancelled</option>
                                <option value="Expired" ${subscription.status == 'Expired' ? 'selected' : ''}>Expired</option>
                            </select>
                        </label>
                        <label class="full-width">Notes
                            <textarea name="notes" rows="3" maxlength="500" placeholder="Optional details..."><c:out value="${subscription.notes}"/></textarea>
                        </label>
                    </div>
                    <div class="form-actions"><a class="button secondary" href="/">Cancel</a><button class="button primary" type="submit">Save subscription</button></div>
                </form>
            </section>
        </div>
    </main>
</div>
</body>
</html>

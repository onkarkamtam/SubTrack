<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>SubTrack | Payment history</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="app-shell">
    <aside class="sidebar">
        <a class="brand" href="/">SubTrack<span>.</span></a>
        <div class="side-label">WORKSPACE</div>
        <a class="side-link" href="/">▦ &nbsp; Overview</a>
        <a class="side-link" href="/subscriptions/new">＋ &nbsp; Add subscription</a>
        <%@ include file="/WEB-INF/jsp/fragments/user-box.jspf" %>
        <div class="side-footer">SUBTRACK · STUDENT PROJECT</div>
    </aside>
    <main class="main-content">
        <header class="topbar"><div><a class="breadcrumb" href="/">Workspace / Overview</a> <span>/</span> <strong>Payment history</strong></div><a class="button secondary" href="/">← Dashboard</a></header>
        <div class="history-grid">
            <section class="panel history-panel">
                <p class="eyebrow">PAYMENT TRACKER</p>
                <h1><c:out value="${subscription.name}"/></h1>
                <p class="muted">Payment records for this subscription.</p>
                <c:if test="${not empty message}"><div class="alert"><c:out value="${message}"/></div></c:if>
                <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
                <div class="history-table-wrap">
                    <table>
                        <thead><tr><th>DATE</th><th>AMOUNT</th><th>METHOD</th><th>NOTES</th></tr></thead>
                        <tbody>
                        <c:forEach var="p" items="${payments}">
                            <tr><td><c:out value="${p.paymentDate}"/></td><td>$ <fmt:formatNumber value="${p.amount}" minFractionDigits="2" maxFractionDigits="2"/></td><td><c:out value="${p.paymentMethod}"/></td><td><c:out value="${p.notes}"/></td></tr>
                        </c:forEach>
                        <c:if test="${empty payments}"><tr><td colspan="4" class="empty-cell">No payment records yet. Add the first record using the form.</td></tr></c:if>
                        </tbody>
                    </table>
                </div>
            </section>
            <section class="panel add-payment-panel">
                <p class="eyebrow">NEW RECORD</p>
                <h2>Record a payment</h2>
                <p class="muted">This records a payment for tracking; it does not charge a card or process money.</p>
                <form method="post" action="/subscriptions/${subscription.id}/payments" class="data-form compact-form"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <label>Payment date *<input type="date" name="paymentDate" value="${today}" required></label>
                    <label>Amount ($) *<input type="number" name="amount" min="0.01" step="0.01" value="<fmt:formatNumber value="${subscription.amount}" minFractionDigits="2" maxFractionDigits="2" groupingUsed="false"/>" required></label>
                    <label>Payment method
                        <select name="paymentMethod"><option value="UPI">UPI</option><option value="Card">Card</option><option value="Net Banking">Net Banking</option><option value="Cash">Cash</option><option value="Other">Other</option></select>
                    </label>
                    <label>Notes<textarea name="notes" rows="3" maxlength="300" placeholder="Optional notes"></textarea></label>
                    <button class="button primary" type="submit">Save payment record</button>
                </form>
            </section>
        </div>
    </main>
</div>
</body>
</html>
